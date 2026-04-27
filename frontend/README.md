# Frontend

## 启动

```bash
npm install
npm run dev
```

默认开发地址：

- `http://localhost:5173`

Vite 已经代理以下后端接口到 `http://localhost:8080`：

- `/api`
- `/recommend`

## 目录结构

```text
frontend
├── index.html
├── jsconfig.json
├── package.json
├── vite.config.js
└── src
    ├── App.vue
    ├── main.js
    ├── api
    │   ├── behavior.js
    │   ├── http.js
    │   ├── merchant.js
    │   ├── order.js
    │   ├── product.js
    │   ├── recommend.js
    │   └── user.js
    ├── assets
    │   └── main.css
    ├── components
    │   ├── AppHeader.vue
    │   └── ProductCard.vue
    ├── layouts
    │   └── AppShell.vue
    ├── router
    │   └── index.js
    ├── stores
    │   ├── catalog.js
    │   └── user.js
    └── views
        ├── HomeView.vue
        ├── MerchantView.vue
        ├── ProductDetailView.vue
        └── UserCenterView.vue
```
