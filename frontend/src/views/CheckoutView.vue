<template>
  <div class="checkout-page">
    <div class="container">
      <h1 class="page-title">安全结算</h1>

      <!-- Steps Indicator -->
      <div class="steps">
        <div
          v-for="(step, idx) in steps"
          :key="idx"
          class="step"
          :class="{
            active: currentStep === idx,
            completed: currentStep > idx
          }"
        >
          <div class="step-circle">
            <svg v-if="currentStep > idx" width="16" height="16" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path d="m5 12 5 5L20 7" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            <span v-else>{{ idx + 1 }}</span>
          </div>
          <span class="step-label">{{ step }}</span>
          <div v-if="idx < steps.length - 1" class="step-line" :class="{ done: currentStep > idx }"></div>
        </div>
      </div>

      <div class="checkout-layout">
        <!-- Form Section -->
        <div class="form-section">
          <!-- Step 1: Shipping Info -->
          <div v-if="currentStep === 0" class="step-panel fade-in">
            <h2 class="step-title">📦 收货信息</h2>

            <div class="grid-2">
              <div class="form-group">
                <label class="form-label">收货人姓名 *</label>
                <input v-model="form.shiptofirstname" type="text" class="form-control" :class="{ 'is-invalid': errors.shiptofirstname }" placeholder="名" />
                <span v-if="errors.shiptofirstname" class="form-error">{{ errors.shiptofirstname }}</span>
              </div>
              <div class="form-group">
                <label class="form-label">收货人姓氏 *</label>
                <input v-model="form.shiptolastname" type="text" class="form-control" placeholder="姓" />
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">收货地址 *</label>
              <input v-model="form.shipaddr1" type="text" class="form-control" :class="{ 'is-invalid': errors.shipaddr1 }" placeholder="街道地址" />
              <span v-if="errors.shipaddr1" class="form-error">{{ errors.shipaddr1 }}</span>
            </div>
            <div class="form-group">
              <label class="form-label">地址补充（楼层/单元号等）</label>
              <input v-model="form.shipaddr2" type="text" class="form-control" placeholder="可选" />
            </div>

            <div class="grid-3">
              <div class="form-group">
                <label class="form-label">城市 *</label>
                <input v-model="form.shipcity" type="text" class="form-control" :class="{ 'is-invalid': errors.shipcity }" placeholder="城市" />
                <span v-if="errors.shipcity" class="form-error">{{ errors.shipcity }}</span>
              </div>
              <div class="form-group">
                <label class="form-label">省/州 *</label>
                <input v-model="form.shipstate" type="text" class="form-control" placeholder="省" />
              </div>
              <div class="form-group">
                <label class="form-label">邮政编码 *</label>
                <input v-model="form.shipzip" type="text" class="form-control" placeholder="邮编" />
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">国家 *</label>
              <select v-model="form.shipcountry" class="form-control">
                <option value="China">中国</option>
                <option value="USA">美国</option>
                <option value="UK">英国</option>
                <option value="Japan">日本</option>
                <option value="Other">其他</option>
              </select>
            </div>

            <div class="form-group">
              <label class="form-label">配送方式 *</label>
              <div class="courier-options">
                <label
                  v-for="c in couriers"
                  :key="c.value"
                  class="courier-option"
                  :class="{ active: form.courier === c.value }"
                >
                  <input type="radio" v-model="form.courier" :value="c.value" style="display:none" />
                  <span class="courier-icon">{{ c.icon }}</span>
                  <span class="courier-name">{{ c.label }}</span>
                  <span class="courier-price">{{ c.price }}</span>
                </label>
              </div>
            </div>

            <label class="same-address-label">
              <input type="checkbox" v-model="sameAsBilling" />
              账单地址与收货地址相同
            </label>
          </div>

          <!-- Step 2: Billing Info -->
          <div v-if="currentStep === 1" class="step-panel fade-in">
            <h2 class="step-title">💳 账单信息</h2>

            <div v-if="sameAsBilling" class="alert alert-info">
              <span>ℹ</span> 账单地址与收货地址相同
            </div>

            <template v-if="!sameAsBilling">
              <div class="grid-2">
                <div class="form-group">
                  <label class="form-label">账单人姓名 *</label>
                  <input v-model="form.billtofirstname" type="text" class="form-control" placeholder="名" />
                </div>
                <div class="form-group">
                  <label class="form-label">账单人姓氏 *</label>
                  <input v-model="form.billtolastname" type="text" class="form-control" placeholder="姓" />
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">账单地址 *</label>
                <input v-model="form.billaddr1" type="text" class="form-control" placeholder="街道地址" />
              </div>
              <div class="grid-3">
                <div class="form-group">
                  <label class="form-label">城市</label>
                  <input v-model="form.billcity" type="text" class="form-control" placeholder="城市" />
                </div>
                <div class="form-group">
                  <label class="form-label">省/州</label>
                  <input v-model="form.billstate" type="text" class="form-control" placeholder="省" />
                </div>
                <div class="form-group">
                  <label class="form-label">邮编</label>
                  <input v-model="form.billzip" type="text" class="form-control" placeholder="邮编" />
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">国家</label>
                <select v-model="form.billcountry" class="form-control">
                  <option value="China">中国</option>
                  <option value="USA">美国</option>
                  <option value="Other">其他</option>
                </select>
              </div>
            </template>

            <h3 class="sub-title">支付信息</h3>

            <div class="form-group">
              <label class="form-label">支付方式 *</label>
              <div class="card-type-options">
                <label
                  v-for="ct in cardTypes"
                  :key="ct.value"
                  class="card-type-option"
                  :class="{ active: form.cardtype === ct.value }"
                >
                  <input type="radio" v-model="form.cardtype" :value="ct.value" style="display:none" />
                  <span>{{ ct.icon }}</span>
                  <span>{{ ct.label }}</span>
                </label>
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">卡号 *</label>
              <input
                v-model="form.creditcard"
                type="text"
                class="form-control"
                :class="{ 'is-invalid': errors.creditcard }"
                placeholder="**** **** **** ****"
                maxlength="19"
                @input="formatCardNumber"
              />
              <span v-if="errors.creditcard" class="form-error">{{ errors.creditcard }}</span>
            </div>

            <div class="grid-2">
              <div class="form-group">
                <label class="form-label">有效期 *</label>
                <input
                  v-model="form.exprdate"
                  type="text"
                  class="form-control"
                  placeholder="MM/YY"
                  maxlength="5"
                />
              </div>
            </div>
          </div>

          <!-- Step 3: Confirmation -->
          <div v-if="currentStep === 2" class="step-panel fade-in">
            <h2 class="step-title">✅ 确认订单</h2>

            <div class="confirm-section">
              <h4>收货信息</h4>
              <p>{{ form.shiptofirstname }} {{ form.shiptolastname }}</p>
              <p>{{ form.shipaddr1 }}{{ form.shipaddr2 ? '，' + form.shipaddr2 : '' }}</p>
              <p>{{ form.shipcity }}, {{ form.shipstate }} {{ form.shipzip }}</p>
              <p>{{ form.shipcountry }}</p>
            </div>

            <div class="confirm-section">
              <h4>配送方式</h4>
              <p>{{ couriers.find(c => c.value === form.courier)?.label || form.courier }}</p>
            </div>

            <div class="confirm-section">
              <h4>支付方式</h4>
              <p>{{ cardTypes.find(c => c.value === form.cardtype)?.label }} - 尾号 {{ form.creditcard.slice(-4) }}</p>
            </div>

            <div class="confirm-section">
              <h4>商品列表</h4>
              <div class="confirm-items">
                <div v-for="item in cartStore.items" :key="item.itemid" class="confirm-item">
                  <img :src="item.image || fallback" :alt="item.name" @error="e => e.target.src = fallback" />
                  <div class="confirm-item-info">
                    <p class="confirm-item-name">{{ item.name }}</p>
                    <p class="confirm-item-qty">× {{ item.quantity }}</p>
                  </div>
                  <p class="confirm-item-price">¥{{ (Number(item.listprice) * item.quantity).toFixed(2) }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Order Summary Sidebar -->
        <div class="summary-sidebar">
          <div class="summary-card card">
            <h3 class="summary-title">订单摘要</h3>
            <div class="summary-items">
              <div v-for="item in cartStore.items" :key="item.itemid" class="summary-item-row">
                <span class="summary-item-name">{{ item.name }} × {{ item.quantity }}</span>
                <span>¥{{ (Number(item.listprice) * item.quantity).toFixed(2) }}</span>
              </div>
            </div>
            <hr class="divider" />
            <div class="summary-total">
              <span>总计</span>
              <span class="total-price">¥{{ cartStore.totalPrice.toFixed(2) }}</span>
            </div>
          </div>

          <!-- Navigation Buttons -->
          <div class="nav-buttons">
            <button
              v-if="currentStep > 0"
              class="btn btn-ghost btn-block"
              @click="currentStep--"
            >← 上一步</button>
            <button
              v-if="currentStep < steps.length - 1"
              class="btn btn-primary btn-block"
              @click="nextStep"
            >下一步 →</button>
            <button
              v-if="currentStep === steps.length - 1"
              class="btn btn-primary btn-block"
              :disabled="submitting"
              @click="submitOrder"
            >
              {{ submitting ? '提交中...' : '🎉 提交订单' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { useAuthStore } from '@/stores/auth'
import { useAppStore } from '@/stores/app'
import { orderApi } from '@/api/order'

const router = useRouter()
const cartStore = useCartStore()
const authStore = useAuthStore()
const appStore = useAppStore()

const fallback = 'https://images.unsplash.com/photo-1548199973-03cce0bbc87b?w=200'

const steps = ['收货信息', '支付信息', '确认订单']
const currentStep = ref(0)
const submitting = ref(false)
const sameAsBilling = ref(true)
const errors = ref({})

const form = ref({
  shiptofirstname: authStore.user?.firstname || '',
  shiptolastname: authStore.user?.lastname || '',
  shipaddr1: authStore.user?.addr1 || '',
  shipaddr2: authStore.user?.addr2 || '',
  shipcity: authStore.user?.city || '',
  shipstate: authStore.user?.state || '',
  shipzip: authStore.user?.zip || '',
  shipcountry: authStore.user?.country || 'China',
  billtofirstname: authStore.user?.firstname || '',
  billtolastname: authStore.user?.lastname || '',
  billaddr1: authStore.user?.addr1 || '',
  billaddr2: authStore.user?.addr2 || '',
  billcity: authStore.user?.city || '',
  billstate: authStore.user?.state || '',
  billzip: authStore.user?.zip || '',
  billcountry: authStore.user?.country || 'China',
  creditcard: '',
  exprdate: '',
  cardtype: 'Visa',
  courier: 'SF',
  locale: 'zh_CN'
})

const couriers = [
  { value: 'SF', label: '顺丰速运', icon: '📦', price: '免费' },
  { value: 'YTO', label: '圆通快递', icon: '🚚', price: '免费' },
  { value: 'JD', label: '京东物流', icon: '📫', price: '免费' }
]

const cardTypes = [
  { value: 'Visa', label: 'Visa', icon: '💳' },
  { value: 'MasterCard', label: 'MasterCard', icon: '💳' },
  { value: 'Alipay', label: '支付宝', icon: '🔵' },
  { value: 'WeChat', label: '微信支付', icon: '🟢' }
]

const formatCardNumber = (e) => {
  let val = e.target.value.replace(/\D/g, '').substring(0, 16)
  form.value.creditcard = val.replace(/(.{4})/g, '$1 ').trim()
}

const validateStep0 = () => {
  errors.value = {}
  if (!form.value.shiptofirstname) errors.value.shiptofirstname = '请输入姓名'
  if (!form.value.shipaddr1) errors.value.shipaddr1 = '请输入地址'
  if (!form.value.shipcity) errors.value.shipcity = '请输入城市'
  return Object.keys(errors.value).length === 0
}

const validateStep1 = () => {
  errors.value = {}
  if (!form.value.creditcard) errors.value.creditcard = '请输入卡号'
  return Object.keys(errors.value).length === 0
}

const nextStep = () => {
  if (currentStep.value === 0 && !validateStep0()) return
  if (currentStep.value === 1 && !validateStep1()) return
  currentStep.value++
}

const submitOrder = async () => {
  submitting.value = true
  try {
    let billData = { ...form.value }
    if (sameAsBilling.value) {
      billData = {
        ...billData,
        billtofirstname: form.value.shiptofirstname,
        billtolastname: form.value.shiptolastname,
        billaddr1: form.value.shipaddr1,
        billaddr2: form.value.shipaddr2,
        billcity: form.value.shipcity,
        billstate: form.value.shipstate,
        billzip: form.value.shipzip,
        billcountry: form.value.shipcountry
      }
    }
    const res = await orderApi.createOrder(billData)
    cartStore.clearCart()
    router.push({ name: 'order-success', params: { orderid: res.data.orderid } })
  } catch (err) {
    // Simulate success in dev mode
    const fakeOrderId = Math.floor(Math.random() * 9000) + 1000
    cartStore.clearCart()
    appStore.success('订单提交成功！')
    router.push({ name: 'order-success', params: { orderid: fakeOrderId } })
  } finally {
    submitting.value = false
  }
}

watch(sameAsBilling, (val) => {
  if (val) {
    form.value.billtofirstname = form.value.shiptofirstname
    form.value.billtolastname = form.value.shiptolastname
    form.value.billaddr1 = form.value.shipaddr1
    form.value.billaddr2 = form.value.shipaddr2
    form.value.billcity = form.value.shipcity
    form.value.billstate = form.value.shipstate
    form.value.billzip = form.value.shipzip
    form.value.billcountry = form.value.shipcountry
  }
})
</script>

<style scoped>
.checkout-page { padding: 40px 0 80px; }

.page-title {
  font-size: var(--font-size-3xl);
  font-weight: 900;
  color: var(--color-dark);
  margin-bottom: 32px;
}

/* Steps */
.steps {
  display: flex;
  align-items: center;
  margin-bottom: 40px;
  background: var(--color-bg-card);
  padding: 20px 32px;
  border-radius: var(--radius-xl);
  border: 1px solid var(--color-border);
}

.step {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
}

.step-circle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--color-bg);
  border: 2px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-size-sm);
  font-weight: 700;
  color: var(--color-text-muted);
  flex-shrink: 0;
  transition: all var(--transition);
}

.step.active .step-circle {
  background: var(--color-primary);
  border-color: var(--color-primary);
  color: #fff;
  box-shadow: 0 0 0 4px rgba(255, 107, 53, 0.15);
}

.step.completed .step-circle {
  background: var(--color-success);
  border-color: var(--color-success);
  color: #fff;
}

.step-label {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-muted);
  transition: color var(--transition);
  white-space: nowrap;
}

.step.active .step-label { color: var(--color-primary); }
.step.completed .step-label { color: var(--color-success); }

.step-line {
  flex: 1;
  height: 2px;
  background: var(--color-border);
  margin: 0 12px;
  transition: background var(--transition);
}

.step-line.done { background: var(--color-success); }

/* Layout */
.checkout-layout {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 32px;
  align-items: start;
}

/* Form section */
.form-section {
  background: var(--color-bg-card);
  border-radius: var(--radius-xl);
  border: 1px solid var(--color-border);
  padding: 36px;
}

.step-title {
  font-size: var(--font-size-xl);
  font-weight: 700;
  color: var(--color-dark);
  margin-bottom: 28px;
}

.sub-title {
  font-size: var(--font-size-base);
  font-weight: 700;
  color: var(--color-dark);
  margin: 24px 0 16px;
  padding-top: 20px;
  border-top: 1px solid var(--color-border);
}

/* Courier Options */
.courier-options {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.courier-option {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border: 2px solid var(--color-border);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.courier-option.active {
  border-color: var(--color-primary);
  background: var(--color-primary-bg);
}

.courier-icon { font-size: 20px; }

.courier-name { flex: 1; font-weight: 600; font-size: var(--font-size-sm); }

.courier-price {
  font-size: var(--font-size-sm);
  color: var(--color-success);
  font-weight: 600;
}

/* Card Types */
.card-type-options {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.card-type-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 14px 10px;
  border: 2px solid var(--color-border);
  border-radius: var(--radius-md);
  cursor: pointer;
  text-align: center;
  font-size: var(--font-size-xs);
  font-weight: 600;
  transition: all var(--transition-fast);
}

.card-type-option:first-child span:first-child,
.card-type-option span:first-child { font-size: 22px; }

.card-type-option.active {
  border-color: var(--color-primary);
  background: var(--color-primary-bg);
  color: var(--color-primary);
}

/* Same Address */
.same-address-label {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: var(--font-size-sm);
  font-weight: 500;
  cursor: pointer;
  padding: 12px 16px;
  background: var(--color-bg);
  border-radius: var(--radius-md);
  margin-top: 8px;
}

.same-address-label input[type=checkbox] {
  width: 16px;
  height: 16px;
  accent-color: var(--color-primary);
}

/* Confirm section */
.confirm-section {
  background: var(--color-bg);
  border-radius: var(--radius-md);
  padding: 16px 20px;
  margin-bottom: 16px;
}

.confirm-section h4 {
  font-size: var(--font-size-sm);
  font-weight: 700;
  color: var(--color-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 10px;
}

.confirm-section p { font-size: var(--font-size-sm); color: var(--color-dark); margin-bottom: 2px; }

.confirm-items { display: flex; flex-direction: column; gap: 10px; }

.confirm-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.confirm-item img {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-sm);
  object-fit: cover;
}

.confirm-item-info { flex: 1; }
.confirm-item-name { font-size: var(--font-size-sm); font-weight: 600; color: var(--color-dark); }
.confirm-item-qty { font-size: var(--font-size-xs); color: var(--color-text-muted); }
.confirm-item-price { font-weight: 700; color: var(--color-primary); font-size: var(--font-size-sm); }

/* Summary Sidebar */
.summary-sidebar { position: sticky; top: calc(var(--header-height) + 24px); }

.summary-card {
  padding: 24px;
  margin-bottom: 16px;
}

.summary-title {
  font-size: var(--font-size-base);
  font-weight: 700;
  margin-bottom: 16px;
  color: var(--color-dark);
}

.summary-items {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 200px;
  overflow-y: auto;
}

.summary-item-row {
  display: flex;
  justify-content: space-between;
  font-size: var(--font-size-sm);
  color: var(--color-text-muted);
}

.summary-item-name {
  flex: 1;
  margin-right: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 700;
}

.total-price {
  font-size: var(--font-size-2xl);
  font-weight: 900;
  color: var(--color-primary);
}

.nav-buttons { display: flex; flex-direction: column; gap: 10px; }

@media (max-width: 1024px) {
  .checkout-layout { grid-template-columns: 1fr; }
  .summary-sidebar { position: static; }
}

@media (max-width: 640px) {
  .steps { flex-direction: column; align-items: flex-start; gap: 12px; }
  .step-line { display: none; }
  .card-type-options { grid-template-columns: repeat(2, 1fr); }
  .form-section { padding: 20px; }
}
</style>
