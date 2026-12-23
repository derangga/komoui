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
      in
      {
        devShells.default = pkgs.mkShell {
          packages = [
            jdk
            pkgs.git
          ] ++ androidCli;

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
          '';
        };
      });
}
