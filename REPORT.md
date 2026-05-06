# Отчёт по практической работе: GUI в Docker через X11

## 1. Цель
Развернуть три оконных приложения в отдельных контейнерах и запускать их одновременно через `docker-compose`:
1. `xeyes`
2. `calc.jar` (Java Swing)
3. `gedit` (доп. приложение)

## 2. Почему выбран X11-проброс
Использован X11-проброс, потому что по условию работы нужен наглядный запуск GUI в Linux-среде:
- контейнеру передаётся переменная `DISPLAY`;
- монтируется сокет X-сервера `/tmp/.X11-unix`;
- передаётся `Xauthority` для аутентификации клиента.

## 3. Структура проекта
```text
docker-gui-lab/
├── docker-compose.yml
├── README.md
├── REPORT.md
├── xeyes/
│   └── Dockerfile
├── java-calc/
│   ├── Dockerfile
│   ├── manifest.mf
│   ├── calc.jar
│   └── src/SwingCalc.java
├── gedit/
│   └── Dockerfile
└── screenshots/
```

## 4. Создание Java GUI-приложения (`calc.jar`)
Исходник: `java-calc/src/SwingCalc.java`.

Сборка выполнялась командами:
```bash
cd java-calc
javac --release 17 -d . src/SwingCalc.java
jar cfm calc.jar manifest.mf SwingCalc.class
```

Почему так:
- `javac` компилирует Swing-приложение в `.class`;
- `manifest.mf` задаёт `Main-Class`, чтобы `java -jar` знал точку входа;
- `jar cfm` собирает исполняемый JAR.

## 5. Docker-образы

### 5.1 Контейнер `xeyes`
База: `ubuntu:22.04`.
Установлены:
- `x11-apps` (содержит `xeyes`)
- `xauth`, `libx11-6`, `libxt6` (графические/X11-зависимости)

Команда запуска в контейнере:
```dockerfile
CMD ["xeyes"]
```

### 5.2 Контейнер `calc.jar`
База: `eclipse-temurin:17-jdk-jammy`.
Установлены X11-зависимости (`xauth`, `libx11-6`, `libxt6`) и скопирован `calc.jar`.

Команда запуска:
```dockerfile
CMD ["java", "-jar", "/opt/app/calc.jar"]
```

Почему OpenJDK 17:
- актуальный LTS-рантайм;
- компактный `slim`-образ;
- достаточно для Swing GUI.

### 5.3 Контейнер `gedit`
База: `ubuntu:22.04`.
Установлены:
- `gedit` (доп. GUI-приложение)
- `xauth` для доступа к X-серверу.

## 6. Одновременный запуск через Docker Compose
В `docker-compose.yml` для каждого сервиса:
- `environment: DISPLAY=${DISPLAY}`
- `volumes: /tmp/.X11-unix:/tmp/.X11-unix`
- проброс `~/.Xauthority` в `/root/.Xauthority` (read-only)

Команды запуска для Linux-хоста:
```bash
cd docker-gui-lab
xhost +local:
docker compose build
docker compose up
```

Команды запуска для macOS:
```bash
brew install --cask xquartz
open -a XQuartz
export DISPLAY=host.docker.internal:0
cd docker-gui-lab
docker compose build
docker compose up
```

Остановка:
```bash
docker compose down
```

Почему `xhost +local:`:
- разрешает локальным контейнерам подключение к X-серверу (быстрый учебный вариант).

## 7. Проверка результата
Ожидаемое поведение после `docker compose up`:
- открывается окно `xeyes`;
- открывается окно калькулятора Swing (`calc.jar`);
- открывается окно `gedit`.

## 8. Скриншоты
Добавьте скриншоты в папку `screenshots/` и вставьте в отчёт, например:
```markdown
![xeyes](screenshots/xeyes.png)
![calc](screenshots/calc.png)
![gedit](screenshots/gedit.png)
![compose](screenshots/compose-up.png)
```

## 9. Публикация в GitHub/GitLab
Пример команд:
```bash
cd docker-gui-lab
git init
git add .
git commit -m "Docker GUI lab: xeyes + calc.jar + gedit with compose"
git branch -M main
git remote add origin <URL_ВАШЕГО_РЕПОЗИТОРИЯ>
git push -u origin main
```

После публикации вставьте ссылку на репозиторий в задание.

## 10. Возможные проблемы
1. Нет GUI на macOS/Windows:
- на macOS обязателен XQuartz;
- на Windows обычно нужен VcXsrv;
- без запущенного X-сервера GUI-контейнеры завершатся с `cannot open display`.

2. Ошибка `Can't open display`:
- проверить `echo $DISPLAY`;
- для Linux проверить `xhost +local:`;
- для macOS проверить, что XQuartz установлен и запущен;
- убедиться, что смонтированы `/tmp/.X11-unix` и `.Xauthority`.
