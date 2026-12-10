export interface NameValue {
  name: string
  value: number
}

export interface AdminDashboard {
  studentCount: number
  teacherCount: number
  parentCount: number
  classCount: number
  publishedNoticeCount: number
  pendingLeaveCount: number
  studentsByGrade: NameValue[]
  noticesByScope: NameValue[]
}

export interface TeacherClassStat {
  classId: number
  className: string
  gradeName: string
  studentCount: number
  assignmentCount: number
  submittedCount: number
}

export interface TeacherDashboard {
  classCount: number
  studentCount: number
  publishedAssignmentCount: number
  submissionRate: number
  pendingGradingCount: number
  pendingLeaveCount: number
  classes: TeacherClassStat[]
}

export interface ScoreHighlight {
  examId: number
  examName: string
  examDate: string
  totalScore: number
}

export interface GrowthHighlight {
  recordId: number
  title: string
  category: string
  occurredAt: string
}

export interface ReplyHighlight {
  messageId: number
  subject: string
  content: string
  repliedAt: string
}

export interface LeaveHighlight {
  leaveId: number
  leaveType: string
  status: string
  startAt: string
}

export interface StudentDashboard {
  studentId: number
  studentName: string
  studentNo: string
  unreadNoticeCount: number
  pendingAssignmentCount: number
  pendingLeaveCount: number
  latestScore?: ScoreHighlight
  latestGrowth?: GrowthHighlight
  latestTeacherReply?: ReplyHighlight
}

export interface ParentDashboard {
  childrenCount: number
  selectedStudentId?: number
  selectedStudentName?: string
  selectedStudentNo?: string
  children: { id: number; label: string; secondary?: string }[]
  unreadNoticeCount: number
  pendingAssignmentCount: number
  latestScore?: ScoreHighlight
  latestLeave?: LeaveHighlight
  latestGrowth?: GrowthHighlight
  latestTeacherReply?: ReplyHighlight
}

