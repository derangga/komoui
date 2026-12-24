{
  description = "KomoUI — Kotlin Multiplatform UI component library";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
    flake-utils.url = "github:numtide/flake-utils";
  };

  outputs = { self, nixpkgs, flake-utils }:
    flake-utils.lib.eachDefaultSystem (system:
      let
        pkgs = import nixpkgs {
          inherit system;
          # android-cli is a closed-source Google binary, so allow only it.
          config.allowUnfreePredicate = pkg:
            builtins.elem (nixpkgs.lib.getName pkg) [ "android-cli" ];
        };
        jdk = pkgs.zulu17;
        # nixpkgs builds android-cli for aarch64-darwin and Linux only, not x86_64-darwin.
        androidCli = pkgs.lib.optional
          (pkgs.lib.meta.availableOn pkgs.stdenv.hostPlatform pkgs.android-cli)
          pkgs.android-cli;
        # Not in nixpkgs. Upstream ships a prebuilt release for Apple Silicon only.
        apksim = pkgs.stdenvNoCC.mkDerivation rec {
          pname = "apksim";
          version = "0.105.0";
          src = pkgs.fetchurl {
            url = "https://github.com/aglose/apksim/releases/download/v${version}/apksim-${version}-macos-arm64.tar.gz";
            sha256 = "072e066ab9b8d5e5e381006cb3c7054a2636a505054d7f205a36857d79d45b14";
          };
          # Stripping would break the signatures of the prebuilt libraries.
          dontFixup = true;
          installPhase = ''
            mkdir -p $out/libexec $out/bin
            cp -R . $out/libexec/apksim
            ln -s $out/libexec/apksim/apksim $out/bin/apksim
          '';
        };
        # A script, not an alias, so it also works with `nix develop -c` and in fish.
        apksimDemo = pkgs.writeShellScriptBin "apksim-demo" ''
          cd "$(git rev-parse --show-toplevel)" || exit 1
          # Android Studio's Run builds into intermediates and deletes the copy in outputs, so take the newest.
          apk=$(ls -t androidApp/build/{outputs,intermediates}/apk/debug/androidApp-debug.apk 2>/dev/null | head -1)
          if [ -z "$apk" ]; then
            echo "No debug APK yet. Run ./gradlew :androidApp:assembleDebug first." >&2
            exit 1
          fi
          exec ${apksim}/bin/apksim --window front --float-on-top --nav-bar buttons --adb emulator "$@" "$apk"
        '';
        apksimDemoTablet = pkgs.writeShellScriptBin "apksim-demo-tablet" ''
          exec ${apksimDemo}/bin/apksim-demo --device tablet "$@"
        '';
        hasApksim = system == "aarch64-darwin";
      in
      {
        devShells.default = pkgs.mkShell {
          packages = [
            jdk
            pkgs.git
          ] ++ androidCli ++ pkgs.lib.optionals hasApksim [ apksim apksimDemo apksimDemoTablet ];

          shellHook = ''
            export JAVA_HOME="${jdk.home}"

            # mkShell points these at a nix Apple SDK that has no iOS simulator. Use the system Xcode.
            unset DEVELOPER_DIR SDKROOT

            # Auto-detect Android SDK installed by Android Studio (macOS default).
            if [ -z "$ANDROID_HOME" ] && [ -d "$HOME/Library/Android/sdk" ]; then
              export ANDROID_HOME="$HOME/Library/Android/sdk"
            fi
            if [ -n "$ANDROID_HOME" ] && [ -z "$ANDROID_SDK_ROOT" ]; then
              export ANDROID_SDK_ROOT="$ANDROID_HOME"
            fi

            echo "KomoUI dev shell"
            echo "  JAVA_HOME=$JAVA_HOME"
            echo "  ANDROID_HOME=''${ANDROID_HOME:-(unset — Android builds will fail)}"
            java -version 2>&1 | head -1
            ${pkgs.lib.optionalString hasApksim ''
              echo "  apksim-demo          open the Android demo on a phone"
              echo "  apksim-demo-tablet   open the Android demo on a tablet"
              echo "  (build it first: ./gradlew :androidApp:assembleDebug)"
            ''}
          '';
        };
      });
}
