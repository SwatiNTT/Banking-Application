@echo off
echo ========================================
echo Testing Bank Transfer System APIs
echo ========================================
echo.

echo 1. Creating Account ACC001 (John Doe - Balance: 5000)
curl -X POST http://localhost:8080/api/bank/accounts -H "Content-Type: application/json" -d "{\"accountNumber\":\"ACC001\",\"accountHolderName\":\"John Doe\",\"balance\":5000.00}"
echo.
echo.

echo 2. Creating Account ACC002 (Jane Smith - Balance: 3000)
curl -X POST http://localhost:8080/api/bank/accounts -H "Content-Type: application/json" -d "{\"accountNumber\":\"ACC002\",\"accountHolderName\":\"Jane Smith\",\"balance\":3000.00}"
echo.
echo.

echo 3. Getting all accounts
curl http://localhost:8080/api/bank/accounts
echo.
echo.

echo 4. Transferring 1000 from ACC001 to ACC002
curl -X POST http://localhost:8080/api/bank/transfer -H "Content-Type: application/json" -d "{\"fromAccountNumber\":\"ACC001\",\"toAccountNumber\":\"ACC002\",\"amount\":1000.00,\"description\":\"Payment for services\"}"
echo.
echo.

echo 5. Checking ACC001 balance after transfer
curl http://localhost:8080/api/bank/accounts/ACC001
echo.
echo.

echo 6. Checking ACC002 balance after transfer
curl http://localhost:8080/api/bank/accounts/ACC002
echo.
echo.

echo 7. Getting transaction history for ACC001
curl http://localhost:8080/api/bank/accounts/ACC001/transactions
echo.
echo.

echo ========================================
echo Testing Complete!
echo ========================================
