FROM debian:stable-slim
COPY libs/ /
COPY app/ /opt/app/
ENTRYPOINT ["/opt/app/bin/${rootArtifactId}"]
