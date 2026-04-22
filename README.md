# MinePro QA Tests

Автоматизированные тесты для системы MinePro (GWT-RPC based application).

## 📋 Описание

Проект содержит интеграционные тесты для проверки функциональности входа в систему MinePro.
Тесты используют GWT-RPC протокол для взаимодействия с сервером.

## 🚀 Быстрый старт

### Предварительные требования

- Java 17+
- Maven 3.8+
- Доступ к серверу MinePro

### Запуск тестов

#### 1. Локальный запуск

```bash
# Установите переменные окружения (опционально, есть значения по умолчанию)
export MINEPRO_BASE_URL="https://your-minepro-server.com"
export MINEPRO_USERNAME="your_username"
export MINEPRO_PASSWORD="your_password"

# Запуск тестов
cd tests
mvn test
```

#### 2. Запуск через Docker

```bash
# Сборка и запуск
cd tests
docker build -t minepro-tests .
docker run -e MINEPRO_BASE_URL="https://your-server.com" \
           -e MINEPRO_USERNAME="admin" \
           -e MINEPRO_PASSWORD="secret" \
           minepro-tests
```

## 📁 Структура проекта

```
tests/
├── src/
│   ├── test/
│   │   ├── java/org/example/
│   │   │   ├── MineProLoginTest.java           # GWT-RPC тесты логина
│   │   │   ├── MineProOAuthLoginTest.java      # OAuth/RPC тесты логина
│   │   │   ├── GwtConstants.java                # GWT-RPC константы
│   │   │   ├── GwtPayloadBuilder.java           # Построитель GWT payload
│   │   │   ├── OAuthConstants.java              # OAuth константы
│   │   │   ├── OAuthCookieManager.java          # Менеджер OAuth cookies
│   │   │   └── SensitiveDataMasker.java         # Маскировка чувствительных данных
│   │   └── resources/
│   │       └── application.yml                  # Конфигурация тестов
│   └── main/                                    # (пустой, только для тестов)
├── docs/
│   └── GWT_PAYLOAD.md                           # Документация GWT-RPC формата
├── pom.xml                                      # Maven конфигурация
├── Dockerfile                                   # Docker образ
└── minepro.crt                                  # SSL сертификат
```

## 🧪 Тестовые сценарии

### GWT-RPC тесты (MineProLoginTest.java)

#### TC-001: Главная страница доступна
Проверка, что главная страница MinePro загружается и возвращает HTTP 200.

#### TC-002: Успешный вход с валидными данными
Проверка успешного входа с корректными username и password.
Ожиемый результат: ответ начинается с `//OK`

#### TC-003: Ошибка входа с неверным паролем
Проверка, что неверный пароль возвращает ошибку.
Ожиемый результат: ответ начинается с `//EX`

#### TC-004: Проверка входа с пустыми полями (Parameterized)
Проверка обработки пустого username.

#### TC-005: Проверка входа с спецсимволами в пароле (Parameterized)
Проверка обработки специальных символов и потенциальных SQL-инъекций.

#### TC-006: Проверка XSS в поле логина
Проверка защиты от XSS атак.

### OAuth/RPC тесты (MineProOAuthLoginTest.java)

#### TC-OAuth-001: Успешный OAuth login и сохранение access_token в cookies
Проверка OAuth авторизации через `/pgrest/rpc/pgrest_login`.
Извлекает `access_token` из ответа и сохраняет в cookies.

#### TC-OAuth-002: OAuth login с неверным паролем
Проверка, что неверный пароль не возвращает `access_token`.

#### TC-OAuth-003: OAuth login с пустыми полями (Parameterized)
Проверка обработки пустого username.

#### TC-OAuth-004: OAuth login с спецсимволами в пароле (Parameterized)
Проверка обработки специальных символов в пароле.

#### TC-OAuth-005: Проверка XSS в OAuth payload
Проверка защиты от XSS атак в OAuth запросах.

#### TC-OAuth-006: OAuth login с сохранённым access_token для последующих запросов
Проверка, что сохранённый в cookies `access_token` автоматически отправляется с запросами.

#### TC-OAuth-007: Несколько последовательных OAuth logins
Проверка стабильности при множественных запросах авторизации.

## ⚙️ Конфигурация

### Переменные окружения

| Переменная | Описание | По умолчанию |
|------------|----------|--------------|
| `MINEPRO_BASE_URL` | Базовый URL сервера MinePro | `https://localhost` |
| `MINEPRO_USERNAME` | Имя пользователя для GWT тестов | `admin` |
| `MINEPRO_PASSWORD` | Пароль для GWT тестов | `admin` |
| `MINEPRO_SSL_KEYSTORE_PATH` | Путь к keystore (опционально) | `` |
| `MINEPRO_SSL_KEYSTORE_PASSWORD` | Пароль keystore | `changeit` |
| `MINEPRO_OAUTH_BASE_URL` | Базовый URL OAuth сервера | `https://dev-services.minepro.tec` |
| `MINEPRO_OAUTH_CLIENT_ID` | OAuth client ID | `Clien01` |
| `MINEPRO_OAUTH_GRANT_TYPE` | OAuth grant type | `Grant01` |
| `MINEPRO_OAUTH_SCOPE` | OAuth scope | `Scope01` |
| `MINEPRO_OAUTH_USERNAME` | OAuth username | `pep_zf_role` |
| `MINEPRO_OAUTH_PASSWORD` | OAuth password | `SvWMWhGcVNIhDDT9NoU6y7CaMwRsRZkR22dIjc/bf5I=` |

## 🔒 Безопасность

- Чувствительные данные (пароли, токены) маскируются в логах
- GWT-RPC токены вынесены в константы
- SSL сертификат импортируется в JVM truststore
- Credentials не логируются в открытом виде

## 📝 Документация GWT-RPC

Подробная документация по формату GWT-RPC payload находится в [docs/GWT_PAYLOAD.md](tests/docs/GWT_PAYLOAD.md)

## 🛠 Технологии

- Java 17
- JUnit 5 (Parameterized Tests)
- Spring Test (Dependency Injection)
- Maven
- Docker (Multi-stage build)
- GWT-RPC Protocol
- OAuth/RPC Authentication
- Jackson (JSON parsing)

## 📊 CI/CD

### GitHub Actions Example

```yaml
name: MinePro Tests
on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Run tests
        run: |
          cd tests
          mvn test
        env:
          MINEPRO_BASE_URL: ${{ secrets.MINEPRO_BASE_URL }}
          MINEPRO_USERNAME: ${{ secrets.MINEPRO_USERNAME }}
          MINEPRO_PASSWORD: ${{ secrets.MINEPRO_PASSWORD }}
```

## 🔧 Устранение проблем

### Тесты падают с ошибкой подключения

1. Проверьте, что `MINEPRO_BASE_URL` доступен
2. Убедитесь, что SSL сертификат импортирован

### GWT-RPC возвращает неожиданные данные

1. Проверьте документацию в `docs/GWT_PAYLOAD.md`
2. Возможно, сервер обновился и нужно обновить GWT токены
3. Используйте браузер для захвата актуального payload

## 📞 Контакты

По вопросам: обращайтесь к владельцу репозитория
