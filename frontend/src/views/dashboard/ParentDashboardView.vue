<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

import { dashboardApi } from '../../api/dashboard'
import type { ParentDashboard } from '../../types/dashboard'

const router = useRouter()
const loading = ref(false)
const dashboard = ref<ParentDashboard | null>(null)
const selectedStudentId = ref<number>()

const pendingTotal = computed(
  () =>
    (dashboard.value?.unreadNoticeCount || 0) +
    (dashboard.value?.pendingAssignmentCount || 0),
)

const leaveStatusNames: Record<string, string> = {
  PENDING: '待审批',
  APPROVED: '已批准',
  REJECTED: '已驳回',
  CANCELLED: '已撤销',
}

const categoryNames: Record<string, string> = {
  STUDY: '学习表现',
  MORAL: '德育表现',
  ACTIVITY: '校园活动',
  HONOR: '荣誉奖励',
  COMPREHENSIVE: '综合评价',
}

async function loadData(studentId?: number) {
  loading.value = true
  try {
    dashboard.value = await dashboardApi.parent(studentId)
    selectedStudentId.value = dashboard.value.selectedStudentId
  } finally {
    loading.value = false
  }
}

function onChildChange(value: number) {
  void loadData(value)
}

function formatDate(value?: string) {
  return value ? new Date(value).toLocaleDateString('zh-CN') : '—'
}

onMounted(() => loadData())
</script>

<template>
  <div v-loading="loading" class="personal-dashboard">
    <section class="personal-hero">
      <div>
        <p>FAMILY OVERVIEW</p>
        <h2>
          {{ dashboard?.childrenCount || 0 }} 个孩子，当前有 {{ pendingTotal }} 项学习提醒
        </h2>
        <span>
          正在查看 {{ dashboard?.selectedStudentName || '孩子' }} 的最近学习、请假和成长情况。
        </span>
      </div>
      <ElSelect
        v-if="(dashboard?.children?.length || 0) > 1"
        v-model="selectedStudentId"
        placeholder="选择孩子"
        style="width: 220px"
        @change="onChildChange"
      >
        <ElOption
          v-for="child in dashboard?.children || []"
          :key="child.id"
          :label="`${child.label}（${child.secondary || ''}）`"
          :value="child.id"
        />
      </ElSelect>
    </section>

    <ElEmpty
      v-if="dashboard && dashboard.childrenCount === 0"
      description="当前账号尚未绑定学生"
    />

    <template v-else>
      <section class="todo-grid">
        <article @click="router.push('/parent/notices')">
          <span>未读通知</span>
          <strong>{{ dashboard?.unreadNoticeCount || 0 }}</strong>
          <small>校园、年级与班级通知</small>
        </article>
        <article @click="router.push('/parent/assignments')">
          <span>待完成作业</span>
          <strong>{{ dashboard?.pendingAssignmentCount || 0 }}</strong>
          <small>查看孩子作业完成情况</small>
        </article>
        <article @click="router.push('/parent/leaves')">
          <span>最近请假</span>
          <strong class="text-value">
            {{ leaveStatusNames[dashboard?.latestLeave?.status || ''] || '暂无' }}
          </strong>
          <small>{{ formatDate(dashboard?.latestLeave?.startAt) }}</small>
        </article>
      </section>

      <section class="info-grid">
        <article class="info-card" @click="router.push('/parent/scores')">
          <header>
            <span>孩子最近成绩</span>
            <small>{{ formatDate(dashboard?.latestScore?.examDate) }}</small>
          </header>
          <template v-if="dashboard?.latestScore">
            <h3>{{ dashboard.latestScore.examName }}</h3>
            <strong class="score-value">{{ dashboard.latestScore.totalScore }}</strong>
            <p>查看成绩趋势与学科分析</p>
          </template>
          <ElEmpty v-else description="暂无已发布成绩" :image-size="54" />
        </article>

        <article class="info-card" @click="router.push('/parent/growth-records')">
          <header>
            <span>最近成长记录</span>
            <small>{{ formatDate(dashboard?.latestGrowth?.occurredAt) }}</small>
          </header>
          <template v-if="dashboard?.latestGrowth">
            <ElTag effect="plain">
              {{ categoryNames[dashboard.latestGrowth.category] || dashboard.latestGrowth.category }}
            </ElTag>
            <h3>{{ dashboard.latestGrowth.title }}</h3>
            <p>查看孩子完整成长档案</p>
          </template>
          <ElEmpty v-else description="暂无家长可见记录" :image-size="54" />
        </article>

        <article class="info-card" @click="router.push('/parent/messages')">
          <header>
            <span>教师最近回复</span>
            <small>{{ dashboard?.latestTeacherReply?.repliedAt ? new Date(dashboard.latestTeacherReply.repliedAt).toLocaleString('zh-CN', { hour12: false }) : '—' }}</small>
          </header>
          <template v-if="dashboard?.latestTeacherReply">
            <h3>{{ dashboard.latestTeacherReply.subject }}</h3>
            <p>{{ dashboard.latestTeacherReply.content }}</p>
            <span class="link-text">查看家校互动</span>
          </template>
          <ElEmpty v-else description="暂无教师回复" :image-size="54" />
        </article>
      </section>
    </template>
  </div>
</template>

<style scoped>
.personal-dashboard {
  display: grid;
  gap: 20px;
}

.personal-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 190px;
  padding: 34px 40px;
  border-radius: 18px;
  color: #fff;
  background:
    radial-gradient(circle at 90% 5%, rgba(116, 188, 255, 0.5), transparent 35%),
    linear-gradient(115deg, #0d397f, #1e6bce 68%, #3988e6);
  box-shadow: 0 18px 38px rgba(23, 80, 157, 0.18);
}

.personal-hero p {
  margin: 0 0 13px;
  color: #c5e2ff;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.16em;
}

.personal-hero h2 {
  margin: 0;
  font-size: 29px;
}

.personal-hero > div > span {
  display: block;
  margin-top: 13px;
  color: rgba(255, 255, 255, 0.72);
}

.todo-grid,
.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.todo-grid article,
.info-card {
  padding: 22px;
  border: 1px solid #e7ecf4;
  border-radius: 15px;
  background: #fff;
  box-shadow: 0 8px 22px rgba(22, 53, 97, 0.05);
  cursor: pointer;
}

.todo-grid span,
.todo-grid strong,
.todo-grid small {
  display: block;
}

.todo-grid span {
  color: #7e8b9f;
  font-size: 12px;
}

.todo-grid strong {
  margin: 7px 0;
  color: #1d5eb9;
  font-size: 32px;
}

.todo-grid .text-value {
  font-size: 23px;
}

.todo-grid small {
  color: #9aa5b5;
  font-size: 11px;
}

.info-card {
  min-height: 210px;
}

.info-card header {
  display: flex;
  justify-content: space-between;
  color: #7d899c;
  font-size: 12px;
}

.info-card h3 {
  margin: 16px 0 8px;
  color: #20324e;
  font-size: 17px;
  line-height: 1.5;
}

.info-card p {
  display: -webkit-box;
  overflow: hidden;
  margin: 0;
  color: #8a96a8;
  font-size: 12px;
  line-height: 1.7;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.score-value {
  display: block;
  margin: 14px 0;
  color: #2463b8;
  font-size: 38px;
}

.link-text {
  display: inline-block;
  margin-top: 12px;
  color: #2463b8;
  font-size: 12px;
}

@media (max-width: 1280px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>

