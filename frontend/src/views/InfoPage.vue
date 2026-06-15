<template>
  <div class="info-page">
    <div class="container">
      <div class="info-content card">
        <h1 class="info-title">{{ pageTitle }}</h1>
        <div class="info-body" v-html="pageContent"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const slug = computed(() => route.params.slug)

const pages = {
  shipping: {
    title: '配送说明',
    content: `<h3>配送方式</h3><p>我们与顺丰速运、圆通快递、京东物流等多家物流公司合作，确保您的宠物安全、快速地送达。</p>
<h3>配送范围</h3><p>目前覆盖全国主要城市，偏远地区请联系客服确认。</p>
<h3>配送时效</h3><p>普通订单 3-5 个工作日送达，加急订单 1-2 个工作日送达（需额外付费）。</p>
<h3>配送费用</h3><p>订单满 ¥99 免运费，未满 ¥99 收取 ¥10 运费。</p>
<h3>签收须知</h3><p>请当面验收包裹，如发现商品损坏请拒收并联系客服。</p>`
  },
  returns: {
    title: '退换货政策',
    content: `<h3>退换货条件</h3><p>自签收之日起 7 天内，商品完好不影响二次销售的情况下，可申请退换货。</p>
<h3>不适用退换货的情况</h3><ul><li>活体宠物一经售出概不退换</li><li>定制类商品</li><li>已拆封使用的宠物用品</li></ul>
<h3>退款流程</h3><p>提交退货申请 → 审核通过 → 寄回商品 → 仓库验收 → 退款到账（3-7 个工作日）</p>
<h3>退货运费</h3><p>因商品质量问题退货，运费由我们承担；因个人原因退货，运费由买家承担。</p>`
  },
  aftermarket: {
    title: '售后服务',
    content: `<h3>联系我们</h3><p>客服邮箱：support@donkeys-petstore.com</p><p>客服电话：400-123-4567</p><p>工作时间：周一至周日 9:00 - 21:00</p>
<h3>质量保障</h3><p>所有商品均经过严格质检，活体宠物附带健康证明。如收到问题商品，请在 24 小时内联系客服。</p>
<h3>宠物健康保障</h3><p>购买活体宠物享有 30 天健康保障，期间出现健康问题可联系我们安排兽医服务。</p>`
  },
  faq: {
    title: '常见问题',
    content: `<h3>如何购买宠物？</h3><p>浏览商品 → 选择规格 → 加入购物车 → 结算付款 → 等待配送。</p>
<h3>如何支付？</h3><p>支持微信支付、支付宝、银联卡、Visa、MasterCard 等多种支付方式。</p>
<h3>如何查询订单？</h3><p>登录后进入"我的订单"页面即可查看所有订单状态。</p>
<h3>如何联系客服？</h3><p>可通过客服电话 400-123-4567 或邮箱 support@donkeys-petstore.com 联系我们。</p>`
  },
  privacy: {
    title: '隐私政策',
    content: `<h3>信息收集</h3><p>我们仅收集提供购物服务所必需的个人信息，包括姓名、联系方式、收货地址等。</p>
<h3>信息使用</h3><p>您的个人信息仅用于订单处理、配送服务和售后支持，不会用于其他商业用途。</p>
<h3>信息保护</h3><p>我们采用行业标准的安全措施保护您的个人信息，所有数据传输均经过加密处理。</p>
<h3>Cookie 使用</h3><p>我们使用必要的 Cookie 来维持登录状态和购物车功能。</p>`
  },
  terms: {
    title: '服务条款',
    content: `<h3>服务说明</h3><p>Donkey's PetStore 提供在线宠物及宠物用品销售服务。使用本平台即表示同意以下条款。</p>
<h3>用户责任</h3><p>用户需保证注册信息真实有效，不得利用平台从事违法违规活动。</p>
<h3>订单与价格</h3><p>所有订单需经确认方为有效，平台保留因价格错误等原因取消订单的权利。</p>
<h3>知识产权</h3><p>平台所有内容（包括但不限于图片、文字、商标）均受知识产权法保护。</p>`
  },
  cookies: {
    title: 'Cookie 设置',
    content: `<h3>什么是 Cookie</h3><p>Cookie 是网站存储在您设备上的小型文本文件，用于记住您的偏好设置。</p>
<h3>我们使用的 Cookie</h3><ul><li><strong>必要 Cookie：</strong>维持登录状态和购物车功能</li><li><strong>偏好 Cookie：</strong>记住您的语言和地区设置</li><li><strong>统计 Cookie：</strong>帮助我们了解网站使用情况</li></ul>
<h3>管理 Cookie</h3><p>您可以在浏览器设置中禁用 Cookie，但这可能影响部分功能的使用。</p>`
  }
}

const pageTitle = computed(() => pages[slug.value]?.title || '未知页面')
const pageContent = computed(() => pages[slug.value]?.content || '<p>该页面不存在。</p>')
</script>

<style scoped>
.info-page {
  padding: 40px 0 64px;
}

.info-content {
  padding: 40px 48px;
  max-width: 800px;
  margin: 0 auto;
}

.info-title {
  font-size: var(--font-size-3xl);
  font-weight: 900;
  color: var(--color-dark);
  margin-bottom: 28px;
}

.info-body :deep(h3) {
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: var(--color-dark);
  margin-top: 24px;
  margin-bottom: 10px;
}

.info-body :deep(p) {
  font-size: var(--font-size-base);
  color: var(--color-text-muted);
  line-height: 1.8;
  margin-bottom: 12px;
}

.info-body :deep(ul) {
  margin: 8px 0 12px 20px;
}

.info-body :deep(li) {
  font-size: var(--font-size-base);
  color: var(--color-text-muted);
  line-height: 1.6;
  margin-bottom: 4px;
}

.info-body :deep(strong) {
  color: var(--color-dark);
}

@media (max-width: 768px) {
  .info-content { padding: 24px 20px; }
}
</style>
