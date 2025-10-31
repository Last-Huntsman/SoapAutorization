<div align="center">
  <h1>🧼 SOAP-сервис управления пользователями и ролями</h1>
  <p>
    <span style="color:#6a5acd; font-weight:600">Spring Boot</span> ·
    <span style="color:#1e90ff; font-weight:600">Spring-WS</span> ·
    <span style="color:#2e8b57; font-weight:600">JPA/Hibernate</span> ·
    <span style="color:#ff8c00; font-weight:600">H2 (in-memory)</span>
  </p>
</div>

---

## 📦 Что это?
Сервис предоставляет SOAP API для CRUD-операций над пользователями и их ролями. Схема описана в `src/main/resources/xsd/user.xsd`, на старте поднимается WSDL и инициализируются базовые роли.

- **Namespace**: `http://zuzukov.org/soapauthorization/soap`
- **SOAP endpoint**: `http://localhost:8080/ws`
- **WSDL**: `http://localhost:8080/ws/users.wsdl`
- **PortType**: `UsersPort`

---

## 📋 Требования
- Java 17
- Maven 3.6+

---

## 🚀 Сборка и запуск
```bash
mvn clean install
mvn spring-boot:run
```

После запуска:
- Endpoint: `http://localhost:8080/ws`
- WSDL: `http://localhost:8080/ws/users.wsdl`

---

## 🧭 Доступные операции
Реализация в `org.zuzukov.soapauthorization.endpoint.UserEndpoint`.

- **getAllUsersWithoutRolesRequest** → список пользователей без ролей
- **getUserByIdRequest** → пользователь с ролями по `id`
- **addUserRequest** → создание пользователя, ответ содержит `userId`
- **updateUserRequest** → обновление пользователя по `id`
- **deleteUserRequest** → удаление пользователя по `id`

Базовый ответ включает `success` и опциональные `errors.error[]` с полями `field`, `message`.

---

## ✅ Валидация
Проверки реализованы в `UserValidator`:
- обязательные: `name`, `login`, `password`
- пароль должен содержать минимум одну заглавную букву и одну цифру
- у пользователя должна быть как минимум одна существующая роль

Инициализация допустимых ролей при старте (`DataInitializer`): `ADMIN`, `USER`, `OPERATOR`, `ANALYST`.

---

## 🌐 Примеры запросов

### PowerShell
> Общие заголовки
```powershell
$headers = @{
  "Content-Type" = "text/xml; charset=utf-8"
  "SOAPAction" = ""
}
```

#### 1) ➕ Добавление пользователя
```powershell
$body = @"
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:soap="http://zuzukov.org/soapauthorization/soap">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:addUserRequest>
         <soap:user>
            <soap:name>Ivan Ivanov</soap:name>
            <soap:login>ivan123</soap:login>
            <soap:password>Secret123</soap:password>
            <soap:roles>
               <soap:role>USER</soap:role>
               <soap:role>ANALYST</soap:role>
            </soap:roles>
         </soap:user>
      </soap:addUserRequest>
   </soapenv:Body>
</soapenv:Envelope>
"@

$response = Invoke-WebRequest -Uri "http://localhost:8080/ws" -Method Post -Headers $headers -Body $body
[xml]$xml = $response.Content
$xml.OuterXml -replace '><', ">`n<"
```

#### 2) 🔁 Обновление пользователя
```powershell
$body = @"
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:soap="http://zuzukov.org/soapauthorization/soap">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:updateUserRequest>
         <soap:user>
            <soap:id>1</soap:id>
            <soap:name>Ivan Ivanov</soap:name>
            <soap:login>ivan123</soap:login>
            <soap:password>NewPass456</soap:password>
            <soap:roles>
               <soap:role>ADMIN</soap:role>
            </soap:roles>
         </soap:user>
      </soap:updateUserRequest>
   </soapenv:Body>
</soapenv:Envelope>
"@

$response = Invoke-WebRequest -Uri "http://localhost:8080/ws" -Method Post -Headers $headers -Body $body
[xml]$xml = $response.Content
$xml.OuterXml -replace '><', ">`n<"
```

#### 3) 🗑️ Удаление пользователя
```powershell
$body = @"
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:soap="http://zuzukov.org/soapauthorization/soap">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:deleteUserRequest>
         <soap:id>1</soap:id>
      </soap:deleteUserRequest>
   </soapenv:Body>
</soapenv:Envelope>
"@

$response = Invoke-WebRequest -Uri "http://localhost:8080/ws" -Method Post -Headers $headers -Body $body
[xml]$xml = $response.Content
$xml.OuterXml -replace '><', ">`n<"
```

#### 4) 🔍 Получение пользователя по ID
```powershell
$body = @"
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:soap="http://zuzukov.org/soapauthorization/soap">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:getUserByIdRequest>
         <soap:id>1</soap:id>
      </soap:getUserByIdRequest>
   </soapenv:Body>
</soapenv:Envelope>
"@

$response = Invoke-WebRequest -Uri "http://localhost:8080/ws" -Method Post -Headers $headers -Body $body
[xml]$xml = $response.Content
$xml.OuterXml -replace '><', ">`n<"
```

#### 5) 📃 Получение всех пользователей (без ролей)
```powershell
$body = @"
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:soap="http://zuzukov.org/soapauthorization/soap">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:getAllUsersWithoutRolesRequest/>
   </soapenv:Body>
</soapenv:Envelope>
"@

$response = Invoke-WebRequest -Uri "http://localhost:8080/ws" -Method Post -Headers $headers -Body $body
[xml]$xml = $response.Content
$xml.OuterXml -replace '><', ">`n<"
```

### curl (Linux/macOS)
```bash
curl -s \
  -H 'Content-Type: text/xml; charset=utf-8' \
  -d '<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:soap="http://zuzukov.org/soapauthorization/soap"><soapenv:Header/><soapenv:Body><soap:getAllUsersWithoutRolesRequest/></soapenv:Body></soapenv:Envelope>' \
  http://localhost:8080/ws
```

---

## 🛢️ H2 Console
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:People`
- User: `sa`
- Password: (пусто)

---

## ⚙️ Архитектура и детали
- Конфигурация SOAP: `WebServiceConfig` регистрирует `MessageDispatcherServlet` на `/ws/*`, поднимает WSDL `users.wsdl` из `xsd/user.xsd`.
- Слой сервиса: `UserService` инкапсулирует бизнес-логику и работу с репозиториями.
- Валидатор: `UserValidator` формирует `ValidationError` в ответах.
- Генерация JAXB-классов: исходя из `xsd/user.xsd` (см. `target/generated-sources/...`).

---

## 🧪 Тестирование
```bash
mvn test
```
Ключевой тест: `UserAddedTest` — создаёт пользователя через endpoint и проверяет сохранение в БД и роли.

---

## 📂 Структура проекта
```
src/
 ├─ main/
 │   ├─ java/org/zuzukov/soapauthorization/
 │   │   ├─ endpoint/            # SOAP endpoints
 │   │   ├─ service/             # Бизнес-логика
 │   │   ├─ repository/          # JPA-репозитории и инициализация ролей
 │   │   ├─ entity/              # JPA-сущности User/Role
 │   │   ├─ dto/                 # Переносимые модели
 │   │   ├─ validate/            # Валидация и мапперы
 │   │   └─ SoapAuthorizationApplication.java
 │   └─ resources/
 │       ├─ application.properties
 │       └─ xsd/
 │          └─ user.xsd
 └─ test/
     └─ java/org/zuzukov/soapauthorization/
         └─ UserAddedTest.java
```

---

## 🧰 Полезные подсказки
- Если включить трассировку SOAP, раскомментируйте в `application.properties` строки логирования для `MessageTracing`/`org.springframework.ws`.
- Проверяйте доступные роли в таблице `ROLE` (инициализируются на старте: `ADMIN`, `USER`, `OPERATOR`, `ANALYST`).

<div align="center" style="margin-top: 16px">
  <b>✨ Удачного тестирования! ✨</b>
</div>