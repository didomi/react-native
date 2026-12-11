require "json"
require "digest"
require "fileutils"
require "net/http"
require "tmpdir"

package = JSON.parse(File.read(File.join(__dir__, "package.json")))

# Version of the native Didomi iOS SDK
didomi_ios_sdk_version = "2.56.0"

# The Didomi iOS SDK is only released on Swift Package Manager (CocoaPods Trunk is read-only since December 2026).
# Pods can't make Xcode embed a Swift package binary in the app, so we download the XCFramework referenced by
# the Swift package (checked against its checksum) and vendor it: CocoaPods then embeds it like any vendored framework.
didomi_http_get = lambda do |url, redirects = 5|
  raise "[Didomi] Too many redirects for #{url}" if redirects.zero?

  response = Net::HTTP.get_response(URI(url))
  case response
  when Net::HTTPSuccess then response.body
  when Net::HTTPRedirection then didomi_http_get.call(response["location"], redirects - 1)
  else raise "[Didomi] Failed to download #{url}: HTTP #{response.code}"
  end
end

didomi_download_xcframework = lambda do |version, destination|
  framework = File.join(destination, "Didomi.xcframework")
  marker = File.join(destination, ".version")
  return if File.directory?(framework) && File.exist?(marker) && File.read(marker).strip == version

  Pod::UI.puts "[Didomi] Downloading the Didomi iOS SDK #{version}"
  package_swift = didomi_http_get.call("https://raw.githubusercontent.com/didomi/didomi-ios-sdk-spm/#{version}/Package.swift")
  url = package_swift[/url:\s*"([^"]+)"/, 1]
  checksum = package_swift[/checksum:\s*"([0-9a-f]+)"/, 1]
  raise "[Didomi] Could not read the XCFramework URL and checksum of didomi-ios-sdk-spm #{version}" unless url && checksum

  Dir.mktmpdir do |tmp|
    zip = File.join(tmp, "Didomi.xcframework.zip")
    File.binwrite(zip, didomi_http_get.call(url))
    actual_checksum = Digest::SHA256.file(zip).hexdigest
    raise "[Didomi] Checksum mismatch for #{url}: expected #{checksum}, got #{actual_checksum}" unless actual_checksum == checksum
    system("unzip", "-q", zip, "-d", tmp) or raise "[Didomi] Failed to unzip #{url}"

    FileUtils.rm_rf(destination)
    FileUtils.mkdir_p(destination)
    FileUtils.mv(File.join(tmp, "Didomi.xcframework"), framework)
    File.write(marker, version)
  end
end

Pod::Spec.new do |s|
  s.name         = "react-native-didomi"
  s.version      = package["version"]
  s.summary      = package["description"]
  s.homepage     = package["homepage"]
  s.license      = package["license"]
  s.authors      = package["author"]

  s.platforms    = { :ios => "15.1", :tvos => "15.1" }
  s.source       = { :git => "https://github.com/didomi/react-native.git", :tag => "#{s.version}" }

  # Not ios/**: the headers of the downloaded ios/Frameworks/Didomi.xcframework are not sources of this pod
  s.source_files = "ios/*.{h,m,mm,swift}", "ios/Extensions/**/*.{h,m,mm,swift}"

  didomi_download_xcframework.call(didomi_ios_sdk_version, File.join(__dir__, "ios", "Frameworks"))
  s.vendored_frameworks = "ios/Frameworks/Didomi.xcframework"

  install_modules_dependencies(s)
end
