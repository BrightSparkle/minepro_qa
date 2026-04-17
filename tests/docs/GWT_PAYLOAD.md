# GWT-RPC Payload Documentation

## Формат GWT-RPC payload

GWT (Google Web Toolkit) использует собственный формат сериализации для RPC вызовов.
Payload представляет собой строку, разделённую символом `|`.

## Структура payload

```
7|0|27|{{BASEURL}}/mine-pro/minepro/|{{GWT_STRONG_NAME}}|{{LOGIN_SERVICE}}|login|...
```

### Поля payload:

| Поле | Описание | Пример |
|------|----------|--------|
| Версия протокола | Версия GWT RPC | `7` |
| Flags | Флаги сериализации | `0` |
| Количество строк | Общее число строк | `27` |
| Module base URL | Базовый URL модуля | `https://example.com/mine-pro/minepro/` |
| GWT Strong Name | Токен сериализации | `99CBB571C716590815FCA016A0E98977` |
| Service name | Полное имя сервиса | `ru.ot.gwt.authorise.client.LoginService` |
| Method name | Имя метода | `login` |
| Type signatures | Сигнатуры типов | `java.util.HashMap/1797211028` |
| Parameters | Параметры метода | `userName\|{{USERNAME}}\|password\|{{PASSWORD}}` |

## Как обновить payload

Если сервер обновился и тесты сломались:

1. Откройте браузер с DevTools
2. Перейдите на страницу логина MinePro
3. Выполните вход
4. В Network tab найдите запрос к `/mine-pro/minepro/login`
5. Скопируйте Request Payload
6. Замените значения `{{USERNAME}}` и `{{PASSWORD}}` на плейсхолдеры
7. Обновите константы в `GwtConstants.java` при необходимости

## Важные заголовки

- `Content-Type: text/x-gwt-rpc; charset=UTF-8`
- `X-GWT-Module-Base: {{BASEURL}}/mine-pro/minepro/`
- `X-GWT-Permutation: {{GWT_PERMUTATION}}`

## Ответы сервера

- `//OK` - успешное выполнение
- `//EX` - ошибка (например, неверный пароль)
- `//0` - пустой ответ
