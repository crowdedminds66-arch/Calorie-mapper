#!/bin/bash
# generate_keystore.sh
# Run this ONCE locally to create your signing keystore.
# Keep keystore.jks safe — losing it means you can't update your app on the Play Store.

set -e

ALIAS="calorie-mapper"
STORE_PASS="changeme123"   # ← change this
KEY_PASS="changeme123"     # ← change this
OUT="keystore.jks"

keytool -genkeypair \
  -v \
  -keystore "$OUT" \
  -alias "$ALIAS" \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -storepass "$STORE_PASS" \
  -keypass "$KEY_PASS" \
  -dname "CN=Calorie Mapper, OU=Dev, O=MyOrg, L=City, S=State, C=US"

echo ""
echo "✅  Keystore created: $OUT"
echo ""
echo "Now encode it for GitHub Actions:"
echo "  base64 -i $OUT | pbcopy   # macOS (copies to clipboard)"
echo "  base64 -w0 $OUT           # Linux"
echo ""
echo "Add these GitHub repository secrets:"
echo "  KEYSTORE_BASE64   → the base64 string above"
echo "  KEYSTORE_PASSWORD → $STORE_PASS"
echo "  KEY_ALIAS         → $ALIAS"
echo "  KEY_PASSWORD      → $KEY_PASS"
