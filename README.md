# DNS Servers Assignment

Simple Java UDP project for a basic DNS lookup simulation.

## How it works

- `Client` sends `QUERY <domain>` to `S1`
- `S1` asks `S2`, then `S3`, then `S4`
- Secondary servers reply with `OK <ip>` or `NOT_FOUND`
- `S1` returns the first valid result to the client

## Ports

- `S1`: `5000`
- `S2`: `5001`
- `S3`: `5002`
- `S4`: `5003`

## Run

Open 4 terminals and start:

```powershell
.\run.ps1 s2
.\run.ps1 s3
.\run.ps1 s4
.\run.ps1 s1
```

## Test

Known domain:

```powershell
.\run.ps1 client example.com
```

Expected output:

```text
Domain: example.com
IP address: 192.168.0.1
```

Unknown domain:

```powershell
.\run.ps1 client unknown.com
```

Expected output:

```text
Error: domain was not found.
```

## Notes

- The script compiles the code automatically
- Each secondary server loads its CSV file at startup
- `S1` waits up to 2 seconds for each server before trying the next one


## Made with
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=black)


## Runs on:

![Windows](https://img.shields.io/badge/Windows-0078D6?style=for-the-badge&logo=windows&logoColor=white)
![Linux](https://img.shields.io/badge/Linux-FCC624?style=for-the-badge&logo=linux&logoColor=black)
![MAC](https://img.shields.io/badge/mac%20os-000000?style=for-the-badge&logo=apple&logoColor=white)


## License

Platform with gamification with AI is distributed under the MIT License. See the `LICENSE` file for more details.

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)


