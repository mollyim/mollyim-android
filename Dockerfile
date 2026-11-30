FROM docker.io/eclipse-temurin:21.0.11_10-jdk-noble@sha256:15ec53e5373fbede42fb2c1ec5b7e3ccbe1b0c9ad232ed67a16ed1b8b47070b6 AS base

# Stage 1: base
# Minimal environment with only system tools. This stage is stable and reusable across merges.

RUN apt-get install -y --no-install-recommends --update \
      curl \
      fd-find \
      git \
      make \
      ripgrep \
      rustup \
      unzip \
      python3 \
 && rm -rf /var/lib/apt/lists/*

# Set a default Git identity
RUN git config --global user.name "builder" \
 && git config --global user.email "builder@docker.local"

FROM base AS toolchain

# Stage 2: toolchain
# Language SDKs, compilers, and build tools.

# Install Android SDK
ARG ANDROID_SDK_DIST="commandlinetools-linux-14742923_latest.zip"
ARG ANDROID_SDK_SHA256="04453066b540409d975c676d781da1477479dde3761310f1a7eb92a1dfb15af7"
ENV ANDROID_HOME=/opt/android-sdk
ENV PATH="$PATH:$ANDROID_HOME/cmdline-tools/latest/bin"

RUN set -eux; \
    curl -fS "https://dl.google.com/android/repository/$ANDROID_SDK_DIST" -o sdk.zip; \
    printf '%s  %s\n' "$ANDROID_SDK_SHA256" "sdk.zip" | sha256sum -c; \
    mkdir -p "$ANDROID_HOME"; \
    unzip -q sdk.zip -d "$ANDROID_HOME/cmdline-tools/"; \
    rm sdk.zip; \
    mv "$ANDROID_HOME/cmdline-tools/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest"; \
    yes | sdkmanager --licenses; \
    sdkmanager "platform-tools"

ARG NDK_VERSION="28.0.13004108"
RUN sdkmanager "ndk;$NDK_VERSION"

ENV ANDROID_NDK_HOME="$ANDROID_HOME/ndk/$NDK_VERSION"

ARG BUILD_TOOLS_VERSION="36.0.0"
RUN sdkmanager "build-tools;${BUILD_TOOLS_VERSION}"

ARG COMPILE_SDK="android-37.0"
RUN sdkmanager "platforms;${COMPILE_SDK}"

# Pre-fetch Gradle wrapper
COPY gradlew /molly/
COPY gradle/wrapper /molly/gradle/wrapper
RUN /molly/gradlew --version

# Set optional read-only Gradle cache (mount at runtime)
ENV GRADLE_RO_DEP_CACHE=/.gradle-ro-cache

# Override project's gradle.properties
COPY gradle.properties.docker /root/.gradle/gradle.properties

FROM toolchain AS source

# Stage 3: source
# Full project source tree.

WORKDIR /molly
COPY . .

FROM source AS assemble

# Stage 4: assemble
# Build stage for the project.

RUN make assemble

FROM scratch AS artifacts

# Stage 5: artifacts
# Build outputs only, laid out exactly as consumers expect.

COPY --from=assemble /molly/app/build/outputs/apk /apk
COPY --from=assemble /molly/app/build/outputs/bundle /bundle

FROM source AS default

# Stage 6: default
# Runnable build environment without prebuilt outputs.
# Left as the final stage so it becomes the default target.

ENTRYPOINT ["make"]
CMD ["help"]
