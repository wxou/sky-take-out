# FreshGo 管理端

Vue 2 + TypeScript + Element UI 管理端，支持生鲜商品、组合商品、订单、员工和数据统计管理。

## 启动

Node.js 14/16：

```powershell
npm install
npm run serve
```

Node.js 17+：

```powershell
npm install
npm run serve:modern-node
npm run build:modern-node
```

项目已移除无法在现代 Node 安装的 `fibers`，并固定 Vue 2.6.10 对应的模板编译器、Sass 和 Node 类型版本。由于 Vue CLI 3 的旧 cssnano 插件与现代 Node 不兼容，生产构建保留提取后的未压缩 CSS。
