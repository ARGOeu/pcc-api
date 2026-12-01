#!/bin/sh

REALM_LIST="rciam"
SUPER_ADMIN_ROLE="${API_AUTH_ENTITLEMENTS_SUPER_ADMIN_ROLE:-super_admin}"
PARENT_GROUP="${API_AUTH_ENTITLEMENTS_PARENT_GROUP:-parent_group}"

set -eu

MAX_ATTEMPTS=60
SLEEP_SECONDS=3

echo "Waiting for Keycloak admin token endpoint to be ready..."

until curl -s -o /dev/null -w "%{http_code}" http://keycloak:8080/ | grep -qE "200|404|301|302"; do
    echo "Waiting for Keycloak..."
    sleep 5
done

echo "Keycloak is up (responding HTTP)"

attempt=1
ACCTOK=""

while [ "$attempt" -le "$MAX_ATTEMPTS" ]; do
    if ! TOKEN_RESPONSE=$(curl -s -X POST \
        "http://keycloak:8080/realms/master/protocol/openid-connect/token" \
        -H "Content-Type: application/x-www-form-urlencoded" \
        -d "username=tempadmin" \
        -d "password=tempadmin" \
        -d "grant_type=password" \
        -d "client_id=admin-cli"); then

        echo "curl request failed, attempt ${attempt}/${MAX_ATTEMPTS}, retrying in ${SLEEP_SECONDS}s..."
        attempt=$((attempt + 1))
        sleep "$SLEEP_SECONDS"
        continue
    fi

    ACCTOK=$(echo "$TOKEN_RESPONSE" | sed 's/.*"access_token":"\([^"]*\)".*/\1/')

    if [ -n "$ACCTOK" ] && [ "$ACCTOK" != "$TOKEN_RESPONSE" ]; then
        echo "Keycloak is ready, got admin token (attempt ${attempt}/${MAX_ATTEMPTS})."
        break
    fi

    echo "Not ready yet, attempt ${attempt}/${MAX_ATTEMPTS}, retrying in ${SLEEP_SECONDS}s..."
    echo "DEBUG: response was: ${TOKEN_RESPONSE}"

    ACCTOK=""
    attempt=$((attempt + 1))
    sleep "$SLEEP_SECONDS"
done

if [ -z "$ACCTOK" ]; then
    echo "ERROR: Keycloak admin token could not be obtained after ${MAX_ATTEMPTS} attempts." >&2
    exit 1
fi

echo "Token obtained successfully."

echo "Configuring Member User Attribute..."

for REALM_NAME in $REALM_LIST; do

    echo ""
    echo "[${REALM_NAME}] Configuring..."

    # Select namespace based on realm
    case "$REALM_NAME" in
        rciam)
            URN_NAMESPACE="urn:rciam.example.org"
            ;;
        ishare)
            URN_NAMESPACE="urn:ishare.test.example.org"
            ;;
        *)
            URN_NAMESPACE="urn:default.example.org"
            echo "Warning: No specific namespace found for '$REALM_NAME'. Using default."
            ;;
    esac

    echo "Using namespace: $URN_NAMESPACE"

    response=$(curl -s -w "\n%{http_code}" -X POST \
        "http://keycloak:8080/realms/${REALM_NAME}/agm/admin/member-user-attribute/configuration" \
        -H "Authorization: Bearer $ACCTOK" \
        -H "Content-Type: application/json" \
        -H "Accept: application/json" \
        -d "{\"userAttribute\": \"localEntitlements\", \"urnNamespace\": \"$URN_NAMESPACE\", \"signatureMessage\": \"RCIAM Support team\"}")

    status=$(echo "$response" | tail -n1)
    resp_body=$(echo "$response" | sed '$d')

    if [ "$status" -ge 200 ] && [ "$status" -lt 300 ]; then
        echo "✓ [${REALM_NAME}] Success"
    else
        echo "✗ [${REALM_NAME}] Failed. HTTP $status"
        echo "DEBUG: body: $resp_body"
        exit 1
    fi

    sleep 1

    # Get Group Management Admin Token

    echo "Getting Group Management Admin Token..."

    if ! TOKEN_AGM_RESPONSE=$(curl -s -X POST \
        "http://keycloak:8080/realms/${REALM_NAME}/protocol/openid-connect/token" \
        -H "Content-Type: application/x-www-form-urlencoded" \
        -d "client_secret=nlKena9eYtF7XMeP8kZD0YU9pStxPggN" \
        -d "client_id=status.page.manage.groups" \
        -d "grant_type=client_credentials"); then

        echo "ERROR: Failed to get group management token"
        exit 1
    fi

    ACCTOK=$(echo "$TOKEN_AGM_RESPONSE" | sed 's/.*"access_token":"\([^"]*\)".*/\1/')

    if [ -z "$ACCTOK" ] || [ "$ACCTOK" = "$TOKEN_AGM_RESPONSE" ]; then
        echo "ERROR: Could not extract access token"
        exit 1
    fi

    echo "Group management token obtained successfully."

    # Create parent group

    response=$(curl -s -w "\n%{http_code}" -X POST \
        "http://keycloak:8080/realms/${REALM_NAME}/agm/account/group-admin/group" \
        -H "Authorization: Bearer $ACCTOK" \
        -H "Content-Type: application/json" \
        -H "Accept: application/json" \
        -d "{\"name\": \"$PARENT_GROUP\"}")

    status=$(echo "$response" | tail -n1)
    resp_body=$(echo "$response" | sed '$d')

    if [ "$status" -ge 200 ] && [ "$status" -lt 300 ]; then
        echo "✅ Success: '${PARENT_GROUP}' group created successfully"
    elif [ "$status" -eq 409 ] && echo "$resp_body" | grep -qiE "already exist(s|ed)"; then
        echo "ℹ️  '${PARENT_GROUP}' group already exists, skipping"
    else
        echo "❌ Failed to create '${PARENT_GROUP}' group. HTTP $status"
        echo "DEBUG: body: $resp_body"
        exit 1
    fi

    sleep 1

    # Retrieve parent group ID

    response=$(curl -s -w "\n%{http_code}" -X GET \
        "http://keycloak:8080/realms/${REALM_NAME}/agm/account/group-admin/groups" \
        -H "Authorization: Bearer $ACCTOK")

    body=$(echo "$response" | sed '$d')
    status=$(echo "$response" | tail -n1)

    if [ "$status" -lt 200 ] || [ "$status" -ge 300 ]; then
        echo "❌ Failed to retrieve groups. HTTP $status"
        echo "DEBUG: body: $body"
        exit 1
    fi

    ID=$(echo "$body" | awk -F'"' '
    {
        for (i=1; i<=NF; i++) {
            if ($i == "id") {
                print $(i+2)
                exit
            }
        }
    }
    ')

    if [ -z "$ID" ]; then
        echo "❌ Failed to retrieve parent group ID"
        exit 1
    fi

    # Create super admin role

    response=$(curl -s -w "\n%{http_code}" -X POST \
        "http://keycloak:8080/realms/${REALM_NAME}/agm/account/group-admin/group/${ID}/roles?name=${SUPER_ADMIN_ROLE}" \
        -H "Authorization: Bearer $ACCTOK" \
        -H "Accept: application/json")

    status=$(echo "$response" | tail -n1)
    resp_body=$(echo "$response" | sed '$d')

    if [ "$status" -ge 200 ] && [ "$status" -lt 300 ]; then
        echo "✅ Success: role '${SUPER_ADMIN_ROLE}' added to '${PARENT_GROUP}' group"
    elif [ "$status" -eq 409 ] && echo "$resp_body" | grep -qiE "already exist(s|ed)|Duplicate resource error"; then
        echo "ℹ️  Role '${SUPER_ADMIN_ROLE}' already exists, skipping"
    else
        echo "❌ Failed to add role '${SUPER_ADMIN_ROLE}' to '${PARENT_GROUP}' group. HTTP $status"
        echo "DEBUG: body: $resp_body"
        exit 1
    fi

    # Create members group

    response=$(curl -s -w "\n%{http_code}" -X POST \
        "http://keycloak:8080/realms/${REALM_NAME}/agm/account/group-admin/group/${ID}/children" \
        -H "Authorization: Bearer $ACCTOK" \
        -H "Content-Type: application/json" \
        -H "Accept: application/json" \
        -d '{
            "name": "members",
            "attributes": {
                "preferred_name": [
                    "members"
                ],
                "description": [
                    "Group containing users with membership access to the application."
                ]
            }
        }')

    status=$(echo "$response" | tail -n1)
    resp_body=$(echo "$response" | sed '$d')

    if [ "$status" -ge 200 ] && [ "$status" -lt 300 ]; then
        echo "✅ Success: members group created successfully"
    elif { [ "$status" -eq 400 ] || [ "$status" -eq 409 ]; } && echo "$resp_body" | grep -qiE "already exist(s|ed)"; then
        echo "ℹ️  members group already exists, skipping"
    else
        echo "❌ Failed to create members group. HTTP $status"
        echo "DEBUG: body: $resp_body"
        exit 1
    fi

    # Assign service account as group admin

    response=$(curl -s -w "\n%{http_code}" -X POST \
        "http://keycloak:8080/realms/${REALM_NAME}/agm/account/group-admin/group/${ID}/admin?username=service-account-status.page.manage.groups" \
        -H "Authorization: Bearer $ACCTOK" \
        -H "Accept: application/json")

    status=$(echo "$response" | tail -n1)
    resp_body=$(echo "$response" | sed '$d')

    if [ "$status" -ge 200 ] && [ "$status" -lt 300 ]; then
        echo "✅ Success: service-account-status.page.manage.groups added as group admin for '${PARENT_GROUP}'"
    elif { [ "$status" -eq 400 ] || [ "$status" -eq 409 ]; } && echo "$resp_body" | grep -qiE "already exist(s|ed)|already (a |an )?(group )?admin|already (been )?(added|assigned)|Duplicate resource error"; then
        echo "ℹ️  Service account is already a group admin, skipping"
    else
        echo "❌ Failed to make service account group admin. HTTP $status"
        echo "DEBUG: body: $resp_body"
        exit 1
    fi

    # Assign admin user to parent group with super admin role

    response=$(curl -s -w "\n%{http_code}" -X POST \
        "http://keycloak:8080/realms/${REALM_NAME}/agm/account/group-admin/group/${ID}/members" \
        -H "Authorization: Bearer $ACCTOK" \
        -H "Content-Type: application/json" \
        -H "Accept: application/json" \
        -d "{
            \"user\": {
                \"username\": \"admin\"
            },
            \"groupRoles\": [
                \"$SUPER_ADMIN_ROLE\"
            ]
        }")

    status=$(echo "$response" | tail -n1)
    resp_body=$(echo "$response" | sed '$d')

    if [ "$status" -ge 200 ] && [ "$status" -lt 300 ]; then
        echo "✅ Success: admin added to '${PARENT_GROUP}' group successfully"
    elif { [ "$status" -eq 400 ] || [ "$status" -eq 409 ]; } && echo "$resp_body" | grep -qiE "already exist(s|ed)|already (a )?member|already (been )?(added|assigned)|Duplicate resource error"; then
        echo "ℹ️  Admin user membership already exists, skipping"
    else
        echo "❌ Failed to add admin to '${PARENT_GROUP}' group. HTTP $status"
        echo "DEBUG: body: $resp_body"
        exit 1
    fi

done

echo ""
echo "All steps completed successfully."

touch /tmp/entitlements-done

sleep 5