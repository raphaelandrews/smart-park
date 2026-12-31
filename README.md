# Smart Park

**1. Clone**

```bash
git clone https://github.com/raphaelandrews/smart-park.git
cd smart-park
```

**2. Start the API**

```bash
./mvnw spring-boot:run
```

## Troubleshooting

- **Port 8080 in use**

  ```bash
  ss -ltnp 'sport = :8080'
  ```

  ```bash
  kill <pid>
  ```

  Or

  ```bash
  kill "$(ss -ltnpH 'sport = :8080' | grep -oP 'pid=\K[0-9]+')"
  ```
