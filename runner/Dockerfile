# Java Academy code runner – compiles and runs learner code with a real JDK.
FROM eclipse-temurin:25-jdk AS build
WORKDIR /build
COPY src ./src
RUN javac --release 25 -d classes src/*.java

FROM eclipse-temurin:25-jdk
LABEL org.opencontainers.image.source="https://github.com/alexkolov/java-academy" \
      org.opencontainers.image.description="Java Academy code runner"
# Unprivileged user; learner programs run as this user too.
RUN useradd --system --uid 10001 --no-create-home --shell /usr/sbin/nologin runner
COPY --from=build /build/classes /app/classes
# Class data sharing archive: makes every learner JVM start faster.
RUN java -Xshare:dump >/dev/null 2>&1 || true
USER 10001
# Shown by /health, so a deploy pipeline can tell when the new image is live.
ARG RUNNER_VERSION=dev
# RUNNER_HEAP is the heap of the runner itself (it compiles in-process); each learner program gets RUN_MEMORY_MB.
ENV WORK_DIR=/tmp/runs \
    PORT=8080 \
    RUNNER_HEAP=384m \
    RUNNER_VERSION=${RUNNER_VERSION}
EXPOSE 8080
CMD ["sh", "-c", "exec java -XX:+UseSerialGC -Xmx${RUNNER_HEAP} -cp /app/classes RunnerServer"]
