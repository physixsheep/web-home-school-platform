<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

import { dashboardApi } from '../../api/dashboard'
import { useAuthStore } from '../../stores/auth'
import type { StudentDashboard } from '../../types/dashboard'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const dashboard = ref<StudentDashboard | null>(null)

const pendingTotal = computed(
  () =>
    (dashboard.value?.unreadNoticeCount || 0) +
    (dashboard.value?.pendingAssignmentCount || 0) +
    (dashboard.value?.pendingLeaveCount || 0),
)

const categoryNames: Record<string, string> = {
  STUDY: '学习表现',
  MORAL: '德育表现',
  ACTIVITY: '校园活动',
  HONOR: '荣誉奖励',
  COMPREHENSIVE: '综合评价',
}

async function loadData() {
  loading.value = true
  try {
    dashboard.value = await dashboardApi.student()
  } finally {
    loading.value = false
  }
}

function formatDate(value?: string) {
  return value ? new Date(value).toLocaleDateString('zh-CN') : '—'
}

function formatTime(value?: string) {
  return value ? new Date(value).toLocaleString('zh-CN', { hour12: false }) : '—'
}

onMounted(loadData)
</script>

<template>
  <div v-loading="loading" class="personal-dashboard">
    <section class="personal-hero">
      <div>
        <p>STUDENT OVERVIEW</p>
        <h2 v-if="pendingTotal">
          {{ auth.user?.realName }}，今天有 {{ pendingTotal }} 项待处理事项
        </h2>
        <h2 v-else>{{ auth.user?.realName }}，当前暂无待处理事项</h2>
        <span>
          未读通知 {{ dashboard?.unreadNoticeCount || 0 }} 条，
          待提交作业 {{ dashboard?.pendingAssignmentCount || 0 }} 项，
          审批中请假 {{ dashboard?.pendingLeaveCount || 0 }} 条。
        </span>
      </div>
      <div class="identity-chip">
        <strong>{{ dashboard?.studentNo || auth.user?.username }}</strong>
        <span>学生账号</span>
      </div>
    </section>

    <section class="todo-grid">
      <article @click="router.push('/student/notices')">
        <span>未读通知</span>
        <strong>{{ dashboard?.unreadNoticeCount || 0 }}</strong>
        <small>查看校园与班级通知</small>
      </article>
      <article @click="router.push('/student/assignments')">
        <span>待提交作业</span>
        <strong>{{ dashboard?.pendingAssignmentCount || 0 }}</strong>
        <small>含退回后待重交作业</small>
      </article>
      <article @click="router.push('/student/leaves')">
        <span>审批中请假</span>
        <strong>{{ dashboard?.pendingLeaveCount || 0 }}</strong>
        <small>查看请假审批进度</small>
      </article>
    </section>

    <section class="info-grid">
      <article class="info-card" @click="router.push('/student/scores')">
        <header>
          <span>最近考试成绩</span>
          <small>{{ formatDate(dashboard?.latestScore?.examDate) }}</small>
        </header>
        <template v-if="dashboard?.latestScore">
          <h3>{{ dashboard.latestScore.examName }}</h3>
          <strong class="score-value">{{ dashboard.latestScore.totalScore }}</strong>
          <p>查看成绩趋势和学科分析</p>
        </template>
        <ElEmpty v-else description="暂无已发布成绩" :image-size="54" />
      </article>

      <article class="info-card" @click="router.push('/student/growth-records')">
        <header>
          <span>最近成长记录</span>
          <small>{{ formatDate(dashboard?.latestGrowth?.occurredAt) }}</small>
        </header>
        <template v-if="dashboard?.latestGrowth">
          <ElTag effect="plain">
            {{ categoryNames[dashboard.latestGrowth.category] || dashboard.latestGrowth.category }}
          </ElTag>
          <h3>{{ dashboard.latestGrowth.title }}</h3>
          <p>查看完整成长档案</p>
        </template>
        <ElEmpty v-else description="暂无成长记录" :image-size="54" />
      </article>

      <article class="info-card" @click="router.push('/student/messages')">
        <header>
          <span>教师最近回复</span>
          <small>{{ formatTime(dashboard?.latestTeacherReply?.repliedAt) }}</small>
        </header>
        <template v-if="dashboard?.latestTeacherReply">
          <h3>{{ dashboard.latestTeacherReply.subject }}</h3>
          <p class="reply-preview">{{ dashboard.latestTeacherReply.content }}</p>
          <span class="link-text">查看家校留言</span>
        </template>
        <ElEmpty v-else description="暂无教师回复" :image-size="54" />
      </article>
    </section>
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

.identity-chip {
  min-width: 150px;
  padding: 18px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.1);
  text-align: center;
}

.identity-chip strong,
.identity-chip span {
  display: block;
}

.identity-chip strong {
  font-size: 18px;
}

.identity-chip span {
  margin-top: 6px;
  color: rgba(255, 255, 255, 0.62);
  font-size: 11px;
}

.todo-grid,
.info-grid {
  display: grid;
  gap: 16px;
}

.todo-grid {
  grid-template-columns: repeat(3, 1fr);
}

.info-grid {
  grid-template-columns: repeat(3, 1fr);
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

