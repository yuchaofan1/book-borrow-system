<template>
  <div class="page book-page">
    <header class="page-head">
      <div class="page-head-copy">
        <p class="eyebrow">COLLECTION · 馆藏</p>
        <h1 class="page-title">馆藏图书</h1>
        <p class="page-sub">在书页之间，遇见另一种生活。挑一本喜欢的书，把它带回去读几天。</p>
      </div>
      <div class="head-actions">
        <span class="collection-count">共 {{ total }} 本馆藏</span>
        <el-button v-if="isAdmin" type="primary" @click="openAdd">新增图书</el-button>
      </div>
    </header>

    <section class="filter-bar">
      <div class="search-field">
        <el-input
          v-model="keyword"
          placeholder="按书名或作者搜索"
          clearable
          @keyup.enter="search"
        >
          <template #prefix><span class="search-mark">⌕</span></template>
        </el-input>
      </div>
      <el-button type="primary" @click="search">搜索</el-button>
      <el-button @click="reset">重置</el-button>
      <span v-if="!isAdmin" class="filter-note">普通用户可借阅，增删改由管理员操作</span>
    </section>

    <section v-loading="loading" class="shelf-grid">
      <article v-for="row in bookList" :key="row.id" class="book-card">
        <router-link :to="`/book/${row.id}`" class="book-cover-link">
          <div class="book-cover" :class="coverClass(row.category, row.id)">
            <span class="cover-category">{{ row.category || '未分类' }}</span>
            <span class="cover-title">{{ row.bookName }}</span>
            <span class="cover-glyph">{{ bookGlyph(row.bookName) }}</span>
          </div>
        </router-link>

        <div class="book-content">
          <div class="book-status">
            <span class="stock" :class="{ empty: row.stock <= 0 }">
              <i></i>库存 {{ row.stock }}
            </span>
            <el-tag size="small" :type="row.status === 0 ? 'danger' : 'success'" effect="plain">
              {{ row.status === 0 ? '已下架' : '在架' }}
            </el-tag>
          </div>

          <p class="book-line"><span>作者</span>{{ row.author || '佚名' }}</p>
          <p class="book-line"><span>出版</span>{{ row.publisher || '—' }}</p>

          <div class="book-actions">
            <el-button
              class="borrow-btn"
              type="primary"
              :disabled="row.stock <= 0 || row.status === 0"
              @click="borrowBook(row)"
            >
              {{ borrowText(row) }}
            </el-button>

            <el-dropdown v-if="isAdmin" trigger="click" @command="handleAdminCommand">
              <button class="manage-btn" type="button">管理 <span>⌄</span></button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item :command="{ action: 'toggle', row }">
                    {{ row.status === 0 ? '重新上架' : '下架此书' }}
                  </el-dropdown-item>
                  <el-dropdown-item :command="{ action: 'edit', row }">编辑信息</el-dropdown-item>
                  <el-dropdown-item class="danger-item" :command="{ action: 'delete', row }">
                    删除此书
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </article>
    </section>

    <el-empty
      v-if="!loading && !bookList.length"
      class="empty-wrap"
      description="没有找到图书，换个关键词试试"
    />

    <div v-if="total > 0" class="shelf-footer">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="size"
        :current-page="page"
        :hide-on-single-page="true"
        @current-change="changePage"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑图书' : '新增图书'" width="540px">
      <el-form :model="bookForm" label-position="top">
        <el-form-item label="书名">
          <el-input v-model="bookForm.bookName"></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="bookForm.category" placeholder="如：计算机 / 文学 / 历史"></el-input>
        </el-form-item>
        <el-form-item label="作者">
          <el-input v-model="bookForm.author"></el-input>
        </el-form-item>
        <el-form-item label="出版社">
          <el-input v-model="bookForm.publisher"></el-input>
        </el-form-item>
        <div class="dialog-row">
          <el-form-item label="库存">
            <el-input v-model.number="bookForm.stock" type="number"></el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="bookForm.status">
              <el-option label="上架" :value="1" />
              <el-option label="下架" :value="0" />
            </el-select>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { coverClass, bookGlyph } from '../utils/bookTheme'
import { readUser } from '../utils/auth'

const currentUser = readUser()
const isAdmin = computed(() => currentUser?.role === 'admin')

const bookList = ref([])
const keyword = ref('')
const page = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const bookForm = ref({})

const load = async () => {
  loading.value = true
  try {
    const data = await request.get('/book/page', {
      params: { page: page.value, size: size.value, keyword: keyword.value || undefined }
    })
    bookList.value = data.list
    total.value = data.total
  } catch (e) {
    // 提示由拦截器统一弹出
  } finally {
    loading.value = false
  }
}

const search = () => {
  page.value = 1
  load()
}

const reset = () => {
  keyword.value = ''
  page.value = 1
  load()
}

const changePage = (p) => {
  page.value = p
  load()
}

const borrowText = (row) => {
  if (row.status === 0) return '已下架'
  if (row.stock <= 0) return '暂无库存'
  return '借阅'
}

const borrowBook = async (row) => {
  if (!currentUser) {
    ElMessage.error('请先登录')
    return
  }
  try {
    await request.post('/borrow/add', { userId: currentUser.id, bookId: row.id })
    ElMessage.success(`《${row.bookName}》借阅成功`)
    load()
  } catch (e) {
    // 库存不足、重复借阅等提示由拦截器统一弹出
  }
}

const openAdd = () => {
  isEdit.value = false
  bookForm.value = { bookName: '', author: '', publisher: '', category: '未分类', stock: 1, status: 1 }
  dialogVisible.value = true
}

const openEdit = (row) => {
  isEdit.value = true
  bookForm.value = { ...row }
  dialogVisible.value = true
}

const submit = async () => {
  try {
    if (isEdit.value) {
      await request.put('/book/update', bookForm.value)
      ElMessage.success('修改成功')
    } else {
      await request.post('/book/add', bookForm.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    load()
  } catch (e) {
    // 校验失败提示由拦截器弹出
  }
}

const handleAdminCommand = (command = {}) => {
  const { action, row } = command
  if (!row) return
  if (action === 'toggle') toggleStatus(row)
  if (action === 'edit') openEdit(row)
  if (action === 'delete') delBook(row.id)
}

const toggleStatus = async (row) => {
  try {
    await request.put(`/book/${row.id}/status`, null, {
      params: { status: row.status === 1 ? 0 : 1 }
    })
    ElMessage.success(row.status === 1 ? '已下架' : '已上架')
    load()
  } catch (e) {
    // 提示由拦截器弹出
  }
}

const delBook = async (id) => {
  try {
    await ElMessageBox.confirm('删除后不可恢复，确定删除这本图书吗？', '提示', { type: 'warning' })
    await request.delete(`/book/${id}`)
    ElMessage.success('删除成功')
    load()
  } catch (e) {
    // 取消或删除失败
  }
}

onMounted(load)
</script>

<style scoped>
.book-page {
  padding-top: 4px;
}

.collection-count {
  padding: 7px 13px;
  border: 1px solid rgba(191, 161, 127, 0.55);
  border-radius: 999px;
  color: #80674f;
  background: rgba(255, 250, 241, 0.55);
  font-size: 11px;
  letter-spacing: 0.04em;
}

.search-field {
  width: min(310px, 100%);
}

.search-mark {
  color: #9b836a;
  font-size: 18px;
  line-height: 1;
  transform: rotate(-20deg);
}

.shelf-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 22px;
  min-height: 120px;
}

.book-card {
  overflow: hidden;
  background: rgba(255, 252, 246, 0.88);
  border: 1px solid rgba(196, 170, 140, 0.5);
  border-radius: 14px;
  box-shadow: 0 10px 25px rgba(75, 51, 31, 0.06);
  transition: transform 0.25s ease, box-shadow 0.25s ease, border-color 0.25s ease;
}

.book-card:hover {
  transform: translateY(-4px);
  border-color: rgba(160, 128, 92, 0.72);
  box-shadow: 0 20px 38px rgba(75, 51, 31, 0.13);
}

.book-cover-link {
  display: block;
  text-decoration: none;
}

.book-cover {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  height: 205px;
  padding: 20px 20px 18px 27px;
  overflow: hidden;
  color: #fbf2e4;
  border-radius: 13px 13px 0 0;
  box-shadow: inset 6px 0 0 rgba(255, 248, 235, 0.09);
}

.book-cover::before {
  content: '';
  position: absolute;
  inset: 0;
  background:
    linear-gradient(110deg, rgba(255, 255, 255, 0.08), transparent 34%),
    repeating-linear-gradient(
      90deg,
      rgba(255, 255, 255, 0.035) 0,
      rgba(255, 255, 255, 0.035) 1px,
      transparent 1px,
      transparent 6px
    );
  pointer-events: none;
}

.book-cover::after {
  content: '';
  position: absolute;
  top: 14px;
  bottom: 14px;
  left: 13px;
  width: 1px;
  background: rgba(255, 248, 235, 0.22);
  box-shadow: 3px 0 0 rgba(0, 0, 0, 0.08);
}

.cover-category {
  position: relative;
  z-index: 1;
  align-self: flex-start;
  padding: 4px 9px;
  border: 1px solid rgba(255, 245, 227, 0.35);
  border-radius: 999px;
  color: rgba(255, 248, 235, 0.9);
  font-size: 10px;
  letter-spacing: 0.12em;
}

.cover-title {
  position: relative;
  z-index: 1;
  display: -webkit-box;
  max-width: 96%;
  overflow: hidden;
  font-family: var(--serif);
  font-size: 23px;
  font-weight: 600;
  line-height: 1.42;
  letter-spacing: 0.06em;
  text-shadow: 0 2px 10px rgba(31, 20, 12, 0.18);
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.cover-glyph {
  position: absolute;
  right: 10px;
  bottom: -20px;
  z-index: 0;
  color: rgba(255, 249, 239, 0.14);
  font-family: var(--serif);
  font-size: 82px;
  line-height: 1;
  pointer-events: none;
}

.book-content {
  padding: 15px 18px 17px;
  background: rgba(255, 252, 246, 0.7);
}

.book-status {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 10px;
}

.stock {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #6c7d5d;
  font-size: 11px;
}

.stock i {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #6c8a61;
  box-shadow: 0 0 0 3px rgba(108, 138, 97, 0.12);
}

.stock.empty {
  color: #9a5d4f;
}

.stock.empty i {
  background: #9a5d4f;
  box-shadow: 0 0 0 3px rgba(154, 93, 79, 0.12);
}

.book-line {
  display: flex;
  align-items: baseline;
  gap: 9px;
  margin: 5px 0 0;
  color: #5f4c3b;
  font-size: 12.5px;
  line-height: 1.55;
}

.book-line span {
  flex: 0 0 auto;
  color: #a18d78;
  font-size: 9.5px;
  letter-spacing: 0.1em;
}

.book-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 14px;
  padding-top: 13px;
  border-top: 1px solid rgba(196, 170, 140, 0.28);
}

.borrow-btn {
  flex: 1;
  height: 33px;
  font-size: 12px;
}

.manage-btn {
  height: 33px;
  padding: 0 11px;
  border: 1px solid rgba(191, 161, 127, 0.6);
  border-radius: 999px;
  color: #796550;
  background: rgba(255, 250, 241, 0.55);
  font-size: 11px;
  cursor: pointer;
  white-space: nowrap;
  transition: border-color 0.2s ease, color 0.2s ease, background 0.2s ease;
}

.manage-btn:hover {
  border-color: #a88662;
  color: #4a3020;
  background: #fff8ed;
}

.shelf-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 24px;
}

.dialog-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

@media (max-width: 1020px) {
  .shelf-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .shelf-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .book-cover {
    height: 180px;
  }

  .search-field {
    width: 100%;
  }

  .dialog-row {
    grid-template-columns: 1fr;
    gap: 0;
  }
}
</style>
