# 匿名投票系統實作計劃

## 1. 系統概述

一個不記名的投票系統，支援即時結果展示、PDF 匯出、QR Code 分享連結，並具有防重複投票機制（瀏覽器指紋 + 投票密碼）。

### 1.1 主要功能

1. 單一投票項目建立（支援單選/多選）
2. 投票鎖定機制（投票後不可修改項目及選項）
3. 刪除投票項目
4. 即時顯示投票結果（自動更新，投票前可查看即時票數）
5. PDF 匯出（截圖頁面內容，支援中文顯示）
6. 時間限制功能（可設定有期限或無期限投票）
7. 分享 URL 生成（彈出視窗顯示 QR Code）
8. 多管理員支援（新增、刪除、修改密碼）
9. 圖表顯示（圓餅圖、長條圖）
10. 主頁系統介紹

### 1.2 技術棧

| 類別 | 技術 | 版本 |
|------|------|------|
| 前端框架 | Vue.js 3 (Composition API) | 3.4 |
| 路由 | Vue Router 4 | 4.3 |
| 狀態管理 | Vuex 4 | 4.1 |
| UI 組件庫 | Vuetify 3 | 3.5 |
| 圖表 | Chart.js + vue-chartjs | 4.4 / 5.3 |
| 數據庫 | H2 Database (嵌入式) | - |
| PDF 匯出 | jspdf + jspdf-autotable + html2canvas | 2.5 / 3.8 / 1.4 |
| QR Code | qrcode | 1.5 |
| 指紋識別 | @fingerprintjs/fingerprintjs | 4.2 |
| 後端框架 | Java SpringBoot 3 | 3.2 |
| 建構工具 | Vite (前端) / Maven (後端) | 5.1 / - |
| JWT | jjwt | 0.12 |

---

## 2. 系統架構

### 2.1 項目結構

```
poll-system/
├── frontend/                    # Vue.js 前端專案
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── router/
│       │   └── index.js
│       ├── store/
│       │   └── index.js
│       ├── plugins/
│       │   └── vuetify.js
│       ├── services/
│       │   └── api.js
│       ├── utils/
│       │   ├── fingerprint.js
│       │   └── validators.js
│       ├── components/
│       │   ├── admin/
│       │   │   ├── PollEditor.vue
│       │   │   ├── PollList.vue
│       │   │   └── AdminSettings.vue
│       │   ├── voter/
│       │   │   └── VoteResult.vue
│       │       ├── common/
│       │       │   ├── PollCard.vue
│       │       │   ├── PasswordModal.vue
│       │       │   └── ShareModal.vue
│       │       ├── charts/
│       │       │   ├── PieChart.vue
│       │       │   └── BarChart.vue
│       │       └── voter/
│       │           └── VoteResult.vue
│       └── views/
│           ├── HomeView.vue
│           ├── AdminLogin.vue
│           ├── AdminDashboard.vue
│           ├── VotePage.vue
│           └── ResultPage.vue
└── backend/                     # SpringBoot 後端專案
    ├── pom.xml
    └── src/
        └── main/
            ├── java/com/poll/
            │   ├── PollApplication.java
            │   ├── config/
            │   │   ├── SecurityConfig.java
            │   │   └── CorsConfig.java
            │   ├── controller/
            │   │   ├── AuthController.java
            │   │   ├── PollController.java
            │   │   └── AdminController.java
            │   ├── service/
            │   │   ├── AuthService.java
            │   │   └── PollService.java
            │   ├── repository/
            │   │   ├── AdminRepository.java
            │   │   └── PollRepository.java
            │   ├── entity/
            │   │   ├── Admin.java
            │   │   ├── Poll.java
            │   │   └── Option.java
            │   ├── dto/
            │   │   ├── LoginRequest.java
            │   │   ├── PollRequest.java
            │   │   ├── VoteRequest.java
            │   │   ├── PasswordVerifyRequest.java
            │   │   └── PollResponse.java
            │   ├── security/
            │   │   ├── JwtUtil.java
            │   │   └── JwtAuthenticationFilter.java
            │   └── exception/
            │       └── GlobalExceptionHandler.java
            └── resources/
                ├── application.yml
                └── data.sql
```

### 2.2 系統架構圖

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│   Vue.js        │────▶│   SpringBoot     │────▶│   H2 Database   │
│   Frontend      │     │   Backend API    │     │   (Embedded)    │
│   (Port 5173)   │     │   (Port 8080)    │     │                 │
└─────────────────┘     └─────────────────┘     └─────────────────┘
        │                       │
        │   REST API            │
        │   /api/polls          │
        │   /api/auth           │
        │   /api/admins         │
        └───────────────────────┘
```

---

## 3. 數據模型

### 3.1 Poll (投票)

| 欄位 | 類型 | 說明 |
|------|------|------|
| id | String (UUID) | 投票唯一識別碼 |
| question | String | 投票問題 |
| options | List\<Option\> | 選項列表 |
| type | String | "single" 或 "multiple" |
| password | String | 投票解鎖密碼 |
| timeLimitStart | Long | 開始時間戳（可為 null） |
| timeLimitEnd | Long | 結束時間戳（可為 null） |
| hasVoted | Boolean | 是否已有投票紀錄 |
| createdAt | Long | 建立時間戳 |
| updatedAt | Long | 更新時間戳 |

### 3.2 Option (選項)

| 欄位 | 類型 | 說明 |
|------|------|------|
| id | String (UUID) | 選項唯一識別碼 |
| text | String | 選項文字 |
| votes | List\<String\> | 投票者指紋列表 |

### 3.3 Admin (管理員)

| 欄位 | 類型 | 說明 |
|------|------|------|
| id | Long | 主鍵 |
| username | String | 帳號（唯一） |
| password | String | bcrypt 加密後密碼 |
| role | Enum | SUPER_ADMIN 或 REGULAR_ADMIN |

---

## 4. API 規格

### 4.1 認證 API

| 方法 | 路徑 | 說明 | 請求體 | 回應 |
|------|------|------|--------|------|
| POST | /api/auth/login | 管理員登入 | `{ username, password }` | `{ token }` |
| POST | /api/auth/logout | 管理員登出 | - | `{ success }` |
| GET | /api/auth/verify | 驗證 Token | Header: Authorization | `{ valid }` |

### 4.2 投票 API

| 方法 | 路徑 | 說明 | 請求體 | 回應 |
|------|------|------|--------|------|
| GET | /api/polls | 取得所有投票 | - | `[{ poll }]` |
| GET | /api/polls/:id | 取得單一投票 | - | `{ poll }` |
| POST | /api/polls | 建立投票 | `{ question, options, type, password, timeLimit }` | `{ poll }` |
| PUT | /api/polls/:id | 更新投票 | `{ question, options, type, password, timeLimit }` | `{ poll }` |
| DELETE | /api/polls/:id | 刪除投票 | - | `{ success }` |
| POST | /api/polls/:id/vote | 投票 | `{ optionIds, fingerprint }` | `{ poll }` |
| GET | /api/polls/:id/results | 取得投票結果 | - | `{ poll, statistics }` |
| POST | /api/polls/:id/verify-password | 驗證投票密碼 | `{ password }` | `{ valid }` |

### 4.3 管理員 API

| 方法 | 路徑 | 說明 | 請求體 | 回應 |
|------|------|------|--------|------|
| GET | /api/admins | 取得所有管理員 | - | `[{ id, username }]` |
| POST | /api/admins | 新增管理員 | `{ username, password }` | `{ id, username }` |
| PUT | /api/admins/:id/password | 修改密碼 | `{ oldPassword, newPassword }` | `{ success }` |
| DELETE | /api/admins/:id | 刪除管理員 | - | `{ success }` |

---

## 5. 路由規劃

### 5.1 前端路由

| 路徑 | 組件 | 說明 | 權限 |
|------|------|------|------|
| / | HomeView | 主頁（系統介紹） | 公開 |
| /admin/login | AdminLogin | 管理員登入頁 | 公開 |
| /admin | AdminDashboard | 管理儀表板 | 需登入 |
| /poll/:id | VotePage | 投票頁面 | 公開 |
| /poll/:id/result | ResultPage | 投票結果 | 公開 |

### 5.2 URL 分享格式

```
主頁: http://localhost:5173/
投票頁面: http://localhost:5173/poll/{pollId}
結果頁面: http://localhost:5173/poll/{pollId}/result
```

---

## 6. 功能詳情

### 6.1 管理員功能

#### 6.1.1 登入
- 管理員輸入帳號密碼
- 成功後取得 JWT token
- Token 儲存於 localStorage
- 管理員資訊儲存於 localStorage

#### 6.1.2 管理員設定
- 修改密碼（選擇管理員 → 輸入舊密碼 → 輸入新密碼 → 確認）
- 新增管理員（輸入帳號密碼）
- 刪除管理員（至少保留一個）

#### 6.1.3 建立投票
- 輸入投票問題（必填，最多 200 字）
- 新增選項（至少 2 項，最多 20 項）
- 刪除按鈕與輸入框在同一行
- 選擇投票類型（單選/多選）
- 設定投票密碼（可選）
- 設定時間限制（可選）

#### 6.1.4 編輯投票
- **投票前**：可編輯問題、選項、類型、密碼、時間限制
- **投票後**：鎖定所有編輯功能，僅可刪除

#### 6.1.5 刪除投票
- 確認對話框
- 永久刪除投票及其所有資料

#### 6.1.6 分享功能
- 彈出視窗（v-dialog）顯示分享內容
- 產生投票 URL
- 產生 QR Code
- 一鍵複製連結

### 6.2 投票者功能

#### 6.2.1 主頁功能
- 系統介紹（功能說明、使用流程）
- 聯絡方式或相關資訊

#### 6.2.2 投票流程
1. 透過分享連結進入投票頁面
2. 如有設定密碼，彈出密碼輸入對話框（綠色主題設計）
   - 密碼錯誤顯示繁體中文提示
3. 輸入正確密碼後顯示投票內容
4. 投票區塊上方顯示「即時票數」（未投票者可見）
5. 選擇選項（單選/多選）
6. 單選投票只能選擇一個選項（後端驗證）
7. 提交投票
8. 顯示投票結果

#### 6.2.2 防重複投票機制
1. 瀏覽器指紋辨識（FingerprintJS）
2. localStorage 標記
3. 投票密碼驗證

#### 6.2.3 即時結果顯示
- 投票頁面：投票前即可查看各選項即時票數
- 結果頁面：每 5 秒自動更新
- 顯示各選項票數與百分比

#### 6.2.4 PDF 匯出
- 使用 html2canvas 截圖投票結果頁面
- 支援中文顯示
- 隱藏按鈕（匯出 PDF、分享結果）
- 底部加上匯出時間戳（格式：2026-01-30 11:00:23）

---

## 7. 用戶介面設計

### 7.1 配色方案（綠色主色）

```javascript
{
  primary: '#059669',      // 主色 - 翠綠
  secondary: '#10B981',    // 次要色 - 綠色
  accent: '#34D399',       // 強調色 - 亮綠
  background: '#F8FAFC',   // 背景色 - 灰白
  surface: '#FFFFFF',      // 卡片/面板背景
  error: '#EF4444',        // 錯誤 - 紅色
  warning: '#F59E0B',      // 警告 - 橙色
  info: '#3B82F6',         // 資訊 - 藍色
  success: '#10B981'       // 成功 - 綠色
}
```

### 7.2 頁面佈局

#### 7.2.1 主頁
- Hero 區塊（深綠漸層背景 + 系統標誌 + 標題 + 副標）
- 系統介紹卡片（關於系統、主要功能、使用流程）
- Footer（版權資訊）

#### 7.2.2 管理員登入頁
- 深色漸層背景 + 浮動動畫效果
- 居中卡片設計
- 標誌與標題
- 帳號/密碼輸入框
- 登入按鈕
- 底部標語：「匿名的投票管理系統」

#### 7.2.3 管理儀表板
- 頂部導航列（綠色漸層背景，含「投票管理系統」標題、登入者名稱、設定/登出按鈕）
- 新建投票按鈕
- 投票列表（卡片形式）
  - 投票問題
  - 投票類型
  - 投票人數
  - 時間狀態
  - 操作按鈕（編輯/刪除/分享）

#### 7.2.4 投票頁面
- 綠色漸層頂部導航列（含返回/分享按鈕）
- 投票問題標題（綠色漸層背景）
- 密碼輸入對話框（如有設定，綠色主題）
- 即時票數顯示區塊（投票前可見）
- 選項列表（單選框/多選框）
- 提交按鈕
- 時間狀態提示（如有時間限制）

#### 7.2.5 結果頁面
- 投票問題
- 統計摘要（總投票數）
- 詳細數據表（選項、票數、百分比）
- 圖表顯示（圓餅圖/長條圖）
- 匯出 PDF 按鈕
- 分享結果按鈕（彈出視窗）

#### 7.2.6 分享視窗
- QR Code 顯示（綠色主題）
- 投票連結輸入框
- 一鍵複製功能

---

## 8. 即時更新機制

### 8.1 輪詢策略

```javascript
// 投票頁面 - 未投票者每 5 秒刷新票數
setInterval(async () => {
  const results = await api.getResults(pollId);
  poll.value.options = results.data.poll.options;
}, 5000);

// 結果頁面 - 每 5 秒刷新結果
setInterval(async () => {
  const results = await api.getResults(pollId);
  poll.value = results.data.poll;
}, 5000);
```

### 8.2 投票後自動刷新

投票提交成功後，清除輪詢並跳轉至結果頁面。

---

## 9. PDF 匯出規格

### 9.1 內容結構

1. **頁面截圖**
   - 投票問題
   - 統計摘要（總投票數）
   - 詳細數據表

2. **底部資訊**
   - 匯出時間戳（格式：2026-01-30 11:00:23）

### 9.2 技術實作

- 使用 html2canvas 截圖投票結果卡片
- 隱藏按鈕後截圖，避免按鈕出現在 PDF 中
- 使用 jspdf 將圖片加入 PDF

---

## 10. 安全機制

### 10.1 管理員認證
- JWT Token 認證
- Token 有效期：24 小時
- 密碼使用 BCrypt 加密
- 多管理員支援

### 10.2 防重複投票
- FingerprintJS 瀏覽器指紋
- localStorage 標記
- 投票密碼驗證

### 10.3 投票鎖定
- 一旦有投票紀錄（hasVoted: true）
- 禁止修改投票項目及選項
- 僅允許刪除

### 10.4 單選驗證
- 後端驗證單選投票只能提交一個選項
- 錯誤訊息使用繁體中文

---

## 11. 實作階段

### Phase 1: 項目初始化
- [x] 建立 Vue 3 + Vite 前端專案
- [x] 建立 SpringBoot 後端專案
- [x] 安裝前端所有依賴
- [x] 設定 Vuetify 主題
- [x] 設定 Vue Router
- [x] 設定 Vuex Store
- [x] 設定 H2 Database

### Phase 2: 後端 API
- [x] 實作 JPA Entity 與 Repository
- [x] 實作管理員登入 API
- [x] 實作投票 CRUD API
- [x] 實作投票 API（含防重複檢查）
- [x] 實作結果統計 API
- [x] 實作管理員管理 API（新增、刪除、修改密碼）
- [x] 設定 JWT 安全配置

### Phase 3: 管理員功能
- [x] 管理員登入頁面
- [x] 管理儀表板
- [x] 新建投票表單
- [x] 編輯投票表單
- [x] 刪除投票功能
- [x] 分享功能（URL + QR Code，彈出視窗顯示）
- [x] 管理員設定（修改密碼、新增/刪除管理員）

### Phase 4: 投票者功能
- [x] 投票頁面
- [x] 密碼驗證（繁體中文錯誤提示）
- [x] 投票表單
- [x] 防重複投票檢查
- [x] 投票提交（含單選驗證）
- [x] 即時票數顯示（投票前可見）

### Phase 5: 結果展示
- [x] 即時更新機制
- [x] 詳細數據表顯示
- [x] PDF 匯出功能（截圖方式支援中文）
- [x] 分享結果頁面（彈出視窗）

### Phase 6: 測試與優化
- [x] 單元測試 (基本結構驗證)
- [x] 整合測試 (建構驗證)
- [x] UI/UX 優化
- [x] 錯誤處理優化

### Phase 7: 主頁與配色優化
- [x] 新增主頁（系統介紹）
- [x] 更新配色為綠色主題 (#059669)
- [x] 管理員頁面標題改為白色
- [x] 登入頁底部標語改為「匿名的投票管理系統」
- [x] 密碼輸入視窗重新設計（綠色主題）
- [x] 投票頁面標題顯示優化（支援長標題換行）
- [ ] 分享視窗標頭改為綠色（目前仍是紫色）

---

## 12. 配置文件

### 12.1 後端 application.yml

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:h2:file:./db/poll;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  h2:
    console:
      enabled: true
      path: /h2-console
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    properties:
      hibernate:
        format_sql: true

jwt:
  secret: poll_system_jwt_secret_key_2024_very_long_and_secure
  expiration: 86400000

admin:
  username: admin
  password: admin123
```

### 12.2 前端 .env

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

---

## 13. 本地部署說明

### 13.1 前置需求

- JDK 17+
- Node.js 18+
- Maven 3.8+

### 13.2 啟動順序

#### 1. 啟動後端

```bash
cd backend
mvn spring-boot:run
```

#### 2. 啟動前端

```bash
cd frontend
npm install
npm run dev
```

### 13.3 訪問地址

| 服務 | 地址 |
|------|------|
| 前端 | http://localhost:5173 |
| 後端 API | http://localhost:8080/api |
| H2 Console | http://localhost:8080/h2-console |
| 管理員登入 | http://localhost:5173/admin/login |

### 13.4 H2 Console 連線資訊

| 欄位 | 值 |
|------|------|
| JDBC URL | jdbc:h2:file:./db/poll |
| Username | sa |
| Password | (空白) |

### 13.5 資料庫位置

- 資料庫檔案位置：`backend/db/poll.mv.db`
- 建議定期備份此檔案

---

## 14. 已知問題

1. **分享視窗標頭顏色**：ShareModal.vue 的 modal-title 仍使用紫色漸層 `#6366F1 → #8B5CF6`，應更新為綠色以保持一致

## 15. 待優化項目

1. 統一所有頁面的綠色主題
2. 加入更多圖表視覺化效果
3. 支援中文投票標題自動換行優化

---

## 16. 注意事項

1. H2 為嵌入式資料庫，適合本地開發與小型部署
2. 高並發環境建議更換為 MySQL 或 PostgreSQL
3. 生產環境建議啟用 HTTPS
4. JWT Secret 建議更換為更複雜的值
5. 建議定期備份 `backend/db/poll.mv.db` 檔案
6. PDF 匯出使用 html2canvas 截圖，複雜頁面可能需要調整樣式

---

## 17. 參考文獻

- [Vue.js 3](https://vuejs.org/)
- [Vuetify 3](https://vuetifyjs.com/)
- [Vue Router 4](https://router.vuejs.org/)
- [Vuex 4](https://vuex.vuejs.org/)
- [Spring Boot 3](https://spring.io/projects/spring-boot)
- [H2 Database](https://www.h2database.com/)

- [jsPDF](https://github.com/parallax/jsPDF)
- [html2canvas](https://html2canvas.hertzen.com/)
- [FingerprintJS](https://fingerprintjs.com/)
- [QRCode](https://github.com/soldair/node-qrcode)
