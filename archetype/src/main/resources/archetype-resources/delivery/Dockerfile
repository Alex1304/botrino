FROM debian:stable-slim
COPY libs/ /
COPY app/ /opt/app/
VOLUME /data
ENV BOTRINO_MOUNT=/data
ENTRYPOINT ["/opt/app/bin/${rootArtifactId}"]
CMD ["--batch-mode"]
