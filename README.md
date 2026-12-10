# Дипломный проект: автоматизация проверки покупки тура

Проект содержит UI-тесты учебного приложения «Путешествие дня» (`aqa-shop.jar`). Проверяются покупка тура дебетовой картой и в кредит, ответы банковского симулятора и сохранение результатов в базе данных. Для каждой формы предусмотрены отдельные сценарии успешной операции, отказа банка и валидации полей.

## Документация

- [План автоматизации и тестовые сценарии](docs/Plan.md)
- [Отчёт о тестировании](docs/Report.md)
- [Итоги автоматизации](docs/Summary.md)

## Технологии

- Java 11 и Gradle Wrapper;
- JUnit 5, Selenide, Lombok и Allure;
- локально установленный Chrome или Firefox;
- MySQL или PostgreSQL;
- банковский симулятор в каталоге `gate-simulator`;
- Apache Commons DBUtils для запросов тестов к базе.

Браузер запускается локально на компьютере. Selenium Grid и отдельный контейнер браузера проекту не нужны.

## Требования

1. Windows 10/11.
2. Java 11 или новее. В IntelliJ IDEA откройте **File → Project Structure → Project SDK** и укажите установленный JDK.
3. IntelliJ IDEA с проектом, открытым из `C:\Users\User\IdeaProjects\Diplom`.
4. Установленный Chrome. Если Chrome не запускается, установите Firefox; при его использовании выберите браузер `firefox` в параметрах запуска Gradle.
5. Docker Desktop с запущенным Docker Engine.

## Шаг 1. Запустить базы и банковский симулятор

Запустите Docker Desktop и дождитесь состояния **Engine running**. В IntelliJ IDEA откройте окно **Services** через **View → Tool Windows → Services**, подключите Docker Desktop, если это ещё не сделано, затем запустите Compose-конфигурацию из корневого файла `docker-compose.yml` командой **Run / Up**.

Дождитесь готовности сервисов `mysql`, `postgres` и `gate-simulator`. Нужная база зависит от выбранной конфигурации приложения. MySQL опубликован на порту `13306`, PostgreSQL — `15432`, симулятор банка — `9999`.

Если Compose недоступен в Services, подключите Docker в **Settings → Build, Execution, Deployment → Docker** и включите плагин Docker. В крайнем случае откройте встроенный терминал IntelliJ IDEA в корне проекта и выполните:

    docker compose up -d --build

Проверка состояния контейнеров:

    docker compose ps

## Шаг 2. Запустить тестируемое приложение через Java в IntelliJ IDEA

Создайте конфигурацию **JAR Application**:

1. Откройте **Run → Edit Configurations…** и нажмите **+**.
2. Выберите **JAR Application**.
3. В поле **Path to JAR** укажите `$PROJECT_DIR$\artifacts\aqa-shop.jar`.
4. Выберите Java 11 или новее в поле **JRE**.
5. Вставьте параметры выбранной базы в поле **Program arguments**.
6. Сохраните конфигурацию и нажмите **Run**. Оставьте приложение запущенным на время тестов.

### Параметры приложения для MySQL

    --server.port=8080 --spring.datasource.url=jdbc:mysql://localhost:13306/app --spring.datasource.username=app --spring.datasource.password=pass --spring.payment-gate.url=http://localhost:9999/payment --spring.credit-gate.url=http://localhost:9999/credit

### Параметры приложения для PostgreSQL

Перед переключением остановите приложение кнопкой **Stop** и используйте следующие **Program arguments**:

    --server.port=8080 --spring.datasource.url=jdbc:postgresql://localhost:15432/app --spring.datasource.username=app --spring.datasource.password=pass --spring.payment-gate.url=http://localhost:9999/payment --spring.credit-gate.url=http://localhost:9999/credit

Проверьте, что приложение открывается по адресу `http://localhost:8080`.

## Шаг 3. Запустить тесты из IntelliJ IDEA

Убедитесь, что приложение и контейнеры запущены. Тесты выполняются через Gradle Wrapper:

1. Откройте окно **Gradle** через **View → Tool Windows → Gradle**.
2. В дереве проекта откройте **Tasks → verification → test** и запустите задачу `test`.
3. Чтобы перед тестами очистить предыдущий результат, сначала запустите **Tasks → build → clean**, затем повторно запустите `test`.

По умолчанию тесты используют локальный Chrome. Чтобы выбрать Firefox, создайте Gradle Run Configuration с задачами `clean test` и добавьте в поле **Arguments**:

    --info -Dselenide.browser=firefox

Для MySQL используется адрес `jdbc:mysql://localhost:13306/app`. Чтобы выполнить прогон на PostgreSQL, запустите приложение с параметрами PostgreSQL из шага 2, затем создайте Gradle Run Configuration с задачами `clean test` и аргументами:

    --info -Ddb.url=jdbc:postgresql://localhost:15432/app

Если нужен Firefox вместе с PostgreSQL, укажите обе системные настройки:

    --info -Dselenide.browser=firefox -Ddb.url=jdbc:postgresql://localhost:15432/app

В проекте описано 46 сценариев: четыре проверки результата покупки и 42 проверки полей формы — по 21 для дебетовой и кредитной покупки. Тесты проверяют интерфейс через утверждения Selenide `should`, а результат операций — запросами к базе данных.

HTML-отчёт Gradle находится в `build\reports\tests\test\index.html`, результаты Allure — в `build\allure-results`.

## Шаг 4. Просмотреть Allure-отчёт

В окне **Gradle** запустите задачу **Tasks → other → allureServe**. Gradle соберёт и откроет отчёт в браузере.

## Остановка

1. Остановите приложение кнопкой **Stop** рядом с его конфигурацией запуска в IntelliJ IDEA.
2. Остановите Compose-конфигурацию через окно **Services**.
3. Если остановка из Services недоступна, выполните во встроенном терминале IntelliJ IDEA из корня проекта:

       docker compose down

Команда `docker compose down` останавливает контейнеры и сохраняет данные баз в Docker-томах.


