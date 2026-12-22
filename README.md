# EndCloser

EndCloser is a Paper 1.21.11 plugin for controlling access to The End.

## Features
- Blocks new entry to The End through portals and teleportation initiated by commands or plugins.
- Does not forcibly remove players who are already inside The End.
- Redirects respawns targeting The End to the first loaded normal world while access is closed.
- Saves the open/closed state in `plugins/EndCloser/config.yml`; the state survives restarts.
- Configurable messages and no additional dependencies.

## Commands
| Command | Description |
| --- | --- |
| `/endclose` | Show current status |
| `/endclose status` | Show current status |
| `/endclose close` | Block new entry |
| `/endclose open` | Allow entry |

Permission: `endcloser.admin` (default: operators).

## Installation
1. Download the `EndCloser.jar` artifact from [GitHub Actions](https://github.com/QuantumSystemX/EndCloser/actions).
2. Put it into the server's `plugins` folder.
3. Restart the Paper server.
4. Edit `plugins/EndCloser/config.yml` if needed.

Requires Java 21 and Paper 1.21.11.

## Build
Run `mvn clean package`. The output is `target/EndCloser.jar`.

---

# EndCloser (Русский)

EndCloser — плагин для Paper 1.21.11, предназначенный для управления доступом в измерение Энда.

## Возможности
- Блокирует вход в Энд через порталы и телепортацию, инициированную командами или другими плагинами.
- Не перемещает игроков, которые уже находятся в Энде.
- Если доступ закрыт, перенаправляет возрождение в Энде в первый загруженный обычный мир.
- Сохраняет состояние Энда (открыт/закрыт) в `plugins/EndCloser/config.yml`. Состояние сохраняется после перезапуска сервера.
- Поддерживает настройку сообщений. Дополнительные зависимости не требуются.

## Команды
| Команда | Описание |
| --- | --- |
| `/endclose` | Показывает текущий статус |
| `/endclose status` | Показывает текущий статус |
| `/endclose close` | Закрывает вход в Энд |
| `/endclose open` | Открывает вход в Энд |

Право доступа: `endcloser.admin` (по умолчанию: операторы сервера).

## Установка
1. Скачайте артефакт `EndCloser.jar` из раздела [GitHub Actions](https://github.com/QuantumSystemX/EndCloser/actions).
2. Поместите его в папку `plugins` сервера.
3. Перезапустите сервер Paper.
4. При необходимости измените настройки в `plugins/EndCloser/config.yml`.

Требуются Java 21 и Paper 1.21.11.

## Сборка
Выполните команду `mvn clean package`. Готовый файл появится по пути `target/EndCloser.jar`.
