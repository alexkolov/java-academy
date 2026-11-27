# Java Academy code runner – compiles and runs learner code with a real JDK.
FROM eclipse-temurin:25-jdk AS build
WORKDIR /build
COPY src ./src
RUN javac --release 25 -d classes src/*.java

FROM eclipse-temurin:25-jdk
# Unprivileged user; learner programs run as this user too.
RUN useradd --system --uid 10001 --no-create-home --shell /usr/sbin/nologin runner
COPY --from=build /build/classes /app/classes
# Class data sharing archive: makes every learner JVM start faster.
RUN java -Xshare:dump >/dev/null 2>&1 || true
USER 10001
ENV WORK_DIR=/tmp/runs \
    PORT=8080
EXPOSE 8080
CMD ["java", "-XX:+UseSerialGC", "-Xmx384m", "-cp", "/app/classes", "RunnerServer"]
