<template>
  <div class="page detail-page">
    <header class="page-head">
      <div class="page-head-copy">
        <p class="eyebrow">BOOK DETAIL · 馆藏</p>
        <h1 class="page-title">图书详情</h1>
      </div>
      <div class="head-actions">
        <el-button @click="$router.back()">返回馆藏</el-button>
      </div>
    </header>

    <div v-if="book" class="detail-layout">
      <article class="detail-cover" :class="coverClass(book.category, book.id)">
        <span class="detail-category">{{ book.category || '未分类' }}</span>
        <strong class="detail-cover-title">{{ book.bookName }}</strong>
        <span class="detail-glyph">{{ bookGlyph(book.bookName) }}</span>
        <span class="detail-edition">书香借阅 · 馆藏本</span>
      </article>

      <section class="detail-panel panel">
        <p class="detail-kicker">A BOOK FROM THE COLLECTION</p>
        <h2>{{ book.bookName }}</h2>
        <p class="detail-byline">{{ book.author || '佚名' }}<span>著</span></p>
        <p class="detail-publisher">{{ book.publisher || '出版社未记录' }}</p>

        <div class="detail-meta">
          <div>
            <span>分类</span>
            <strong>{{ book.category || '未分类' }}</strong>
          </div>
          <div>
            <span>库存</span>
            <strong :class="{ 'is-empty': book.stock <= 0 }">{{ book.stock }} 本</strong>
          </div>
          <div>
            <span>状态</span>
            <el-tag :type="book.status === 0 ? 'danger' : 'success'" effect="plain">
              {{ book.status === 0 ? '已下架' : '在架可借' }}
            </el-tag>
          </div>
          <div>
            <span>入库时间</span>
            <strong class="meta-date">{{ fmt(book.createTime) }}</strong>
          </div>
        </div>

        <div class="detail-note">
          <span class="note-mark">书</span>
          <p>每一本书都在等待下一位读者。借期 30 天，读完后记得让它回到书架。</p>
        </div>

        <div class="detail-actions">
          <el-button
            type="primary"
            size="large"
            :disabled="book.stock <= 0 || book.status === 0"
            @click="borrowBook"
          >
            {{ book.status === 0 ? '已下架不可借' : book.stock <= 0 ? '暂无库存' : '借这本书' }}
          </el-button>
          <el-button size="large" @click="$router.push('/book')">继续浏览</el-button>
        </div>
      </section>
    </div>

    <el-empty v-else class="empty-wrap" description="图书不存在或已删除" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { coverClass, bookGlyph } from '../utils/bookTheme'
import { readUser } from '../utils/auth'

const route = useRoute()
const user = readUser()
const book = ref(null)

const fmt = (value) => {
  if (!value) return '—'
  const d = new Date(value)
  if (isNaN(d.getTime())) return value
  const p = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}`
}

const load = async () => {
  try {
    book.value = await request.get(`/book/${route.params.id}`)
  } catch (e) {
    book.value = null
  }
}

const borrowBook = async () => {
  if (!user) {
    ElMessage.error('请先登录')
    return
  }
  try {
    await request.post('/borrow/add', { userId: user.id, bookId: book.value.id })
    ElMessage.success(`《${book.value.bookName}》借阅成功`)
    load()
  } catch (e) {
    // 提示由拦截器统一弹出
  }
}

onMounted(load)
</script>

<style scoped>
.detail-page {
  padding-top: 4px;
}

.detail-layout {
  display: grid;
  grid-template-columns: minmax(240px, 330px) minmax(0, 1fr);
  gap: clamp(28px, 5vw, 64px);
  align-items: start;
  max-width: 980px;
  margin-top: 6px;
}

.detail-cover {
  position: relative;
  display: flex;
  flex-direction: column;
  min-height: 440px;
  padding: 28px 26px 24px 36px;
  overflow: hidden;
  border-radius: 6px 14px 14px 6px;
  color: #fbf2e4;
  box-shadow:
    12px 18px 38px rgba(62, 40, 24, 0.18),
    inset 7px 0 0 rgba(255, 248, 235, 0.12);
}

.detail-cover::before {
  content: '';
  position: absolute;
  inset: 0;
  background:
    linear-gradient(112deg, rgba(255, 255, 255, 0.11), transparent 36%),
    repeating-linear-gradient(
      90deg,
      rgba(255, 255, 255, 0.03) 0,
      rgba(255, 255, 255, 0.03) 1px,
      transparent 1px,
      transparent 7px
    );
  pointer-events: none;
}

.detail-cover::after {
  content: '';
  position: absolute;
  top: 18px;
  bottom: 18px;
  left: 18px;
  width: 1px;
  background: rgba(255, 248, 235, 0.25);
  box-shadow: 4px 0 0 rgba(0, 0, 0, 0.08);
}

.detail-category {
  position: relative;
  z-index: 1;
  align-self: flex-start;
  padding: 4px 10px;
  border: 1px solid rgba(255, 245, 227, 0.4);
  border-radius: 999px;
  color: rgba(255, 248, 235, 0.9);
  font-size: 10px;
  letter-spacing: 0.12em;
}

.detail-cover-title {
  position: relative;
  z-index: 1;
  margin-top: auto;
  margin-bottom: auto;
  max-width: 92%;
  font-family: var(--serif);
  font-size: clamp(26px, 3vw, 36px);
  font-weight: 600;
  line-height: 1.45;
  letter-spacing: 0.08em;
  text-shadow: 0 3px 14px rgba(26, 16, 9, 0.22);
}

.detail-glyph {
  position: absolute;
  right: 12px;
  bottom: -28px;
  z-index: 0;
  color: rgba(255, 249, 239, 0.13);
  font-family: var(--serif);
  font-size: 130px;
  line-height: 1;
}

.detail-edition {
  position: relative;
  z-index: 1;
  padding-top: 14px;
  border-top: 1px solid rgba(255, 245, 227, 0.22);
  color: rgba(255, 248, 235, 0.65);
  font-size: 9px;
  letter-spacing: 0.16em;
}

.detail-panel {
  padding: 34px clamp(24px, 4vw, 48px);
}

.detail-kicker {
  color: #b58a4a;
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.22em;
}

.detail-panel h2 {
  margin: 10px 0 0;
  color: #34271d;
  font-family: var(--serif);
  font-size: clamp(25px, 3vw, 34px);
  font-weight: 600;
  line-height: 1.4;
  letter-spacing: 0.04em;
}

.detail-byline {
  margin-top: 11px;
  color: #5c4938;
  font-size: 14px;
}

.detail-byline span {
  margin-left: 5px;
  color: #a08b75;
  font-size: 10px;
}

.detail-publisher {
  margin-top: 3px;
  color: #9b8874;
  font-size: 11.5px;
}

.detail-meta {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 1px;
  margin-top: 28px;
  overflow: hidden;
  background: rgba(196, 170, 140, 0.25);
  border: 1px solid rgba(196, 170, 140, 0.3);
  border-radius: 10px;
}

.detail-meta > div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  min-height: 52px;
  padding: 10px 14px;
  background: rgba(255, 252, 246, 0.78);
}

.detail-meta span {
  color: #9a8672;
  font-size: 10px;
  letter-spacing: 0.06em;
}

.detail-meta strong {
  color: #4e3b2c;
  font-size: 12.5px;
  font-weight: 600;
}

.detail-meta strong.is-empty {
  color: #9a5d4f;
}

.detail-meta .meta-date {
  font-size: 11px;
  font-weight: 400;
}

.detail-note {
  display: flex;
  gap: 12px;
  margin-top: 24px;
  padding: 16px 17px;
  border-left: 2px solid rgba(181, 138, 74, 0.58);
  background: rgba(245, 234, 218, 0.6);
  border-radius: 0 10px 10px 0;
}

.note-mark {
  display: grid;
  place-items: center;
  flex: 0 0 26px;
  width: 26px;
  height: 26px;
  border: 1px solid rgba(191, 161, 127, 0.65);
  border-radius: 50%;
  color: #8b6643;
  font-family: var(--serif);
  font-size: 12px;
}

.detail-note p {
  color: #7c6854;
  font-size: 12px;
  line-height: 1.8;
}

.detail-actions {
  display: flex;
  gap: 10px;
  margin-top: 28px;
  padding-top: 22px;
  border-top: 1px solid rgba(196, 170, 140, 0.3);
  flex-wrap: wrap;
}

@media (max-width: 860px) {
  .detail-layout {
    grid-template-columns: 1fr;
    max-width: 560px;
  }

  .detail-cover {
    min-height: 280px;
  }
}

@media (max-width: 560px) {
  .detail-meta {
    grid-template-columns: 1fr;
  }

  .detail-panel {
    padding: 24px 18px;
  }
}
</style>
