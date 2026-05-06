FROM ubuntu:22.04

ENV DEBIAN_FRONTEND=noninteractive

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
       x11-apps \
       xauth \
       libx11-6 \
       libxt6 \
    && rm -rf /var/lib/apt/lists/*

CMD ["xeyes"]
