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
