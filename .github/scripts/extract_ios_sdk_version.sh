#!/bin/bash

#----------------------------------------------------------
# Extract iOS SDK version (eg: 1.2.3)
# Returns the iOS SDK current version if match pattern
#----------------------------------------------------------

version=$(sed -n 's|^didomi_ios_sdk_version = "\([^"]*\)".*|\1|p' react-native-didomi.podspec)
if [[ ! $version =~ ^[0-9]+.[0-9]+.[0-9]+$ ]]; then
  echo "Error while getting iOS version"
  exit 1
fi

echo "$version"
