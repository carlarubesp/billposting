# WireMock with the state extension, so the posting-service mock can keep
# each booking between availability, confirmation and cancellation.
FROM wiremock/wiremock:3.13.2@sha256:0d4ecb3e4dc8213fd7a4d37d6a78f6e6b553a6d2e15bd51b0999781282ac61b3

ADD --checksum=sha256:09b16d9704d772c08f34e22ce6d3ac9824a1fac6fdb05c2ba16f953f69adb448 \
    https://repo1.maven.org/maven2/org/wiremock/extensions/wiremock-state-extension-standalone/0.8.2/wiremock-state-extension-standalone-0.8.2.jar \
    /var/wiremock/extensions/wiremock-state-extension-standalone-0.8.2.jar
