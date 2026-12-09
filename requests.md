# Перевірка REST API та PostgreSQL (Заняття 2.1)

## 1. Підняти базу даних у Docker та перевірити таблиці через psql
```bash
docker compose up -d
docker compose exec postgres psql -U runstore -d runstore -c "\dt"
docker compose exec postgres psql -U runstore -d runstore -c "SELECT id, title, category, price FROM running_gear;"
```

## 2. Отримати перелік спорядження та унікальні категорії
```bash
curl -i http://localhost:8080/api/gear
curl -i http://localhost:8080/api/gear/categories
```

## 3. Фільтрація за категорією, діапазоном цін та пошуком за назвою
```bash
curl -i "http://localhost:8080/api/gear?category=GPS-годинники&minPrice=5000&maxPrice=10000&q=Garmin"
```

## 4. Створити новий товар і перевірити, що він зберігся в БД після перезапуску
```bash
curl -i -X POST http://localhost:8080/api/gear \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Hoka Clifton 9",
    "brand": "Hoka",
    "category": "Бігові кросівки",
    "price": 6490.00,
    "description": "Легкі тренувальні кросівки.",
    "previewImageUrl": "/images/hoka-clifton9.jpg",
    "galleryUrls": ["/images/hoka-clifton9.jpg"],
    "specifications": [
      {"title": "Вага", "value": "248 г"}
    ]
  }'
```

## 5. Перевірка обробки помилок 404 та 400
```bash
curl -i http://localhost:8080/api/gear/999
curl -i -X POST http://localhost:8080/api/gear -H "Content-Type: application/json" -d '{"title":"","category":"","price":-10}'
```
