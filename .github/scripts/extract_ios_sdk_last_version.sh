#!/bin/bash

#----------------------------------------------------------
# Extract the last released iOS SDK version (eg: 1.2.3)
# from the tags of the Swift package repository
# (CocoaPods Trunk is read-only since December 2026)
#----------------------------------------------------------

version=$(git ls-remote --tags --refs https://github.com/didomi/didomi-ios-sdk-spm.git \
  | sed 's|.*refs/tags/||' \
  | grep -E '^[0-9]+\.[0-9]+\.[0-9]+$' \
  | sort -V \
  | tail -n1)
if [[ ! $version =~ ^[0-9]+.[0-9]+.[0-9]+$ ]]; then
  echo "Error while getting iOS SDK last version"
  exit 1
fi

echo "$version"
