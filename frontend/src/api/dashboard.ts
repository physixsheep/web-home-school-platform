import { request } from './http'
import type {
  AdminDashboard,
  ParentDashboard,
  StudentDashboard,
  TeacherDashboard,
} from '../types/dashboard'

export const dashboardApi = {
  admin() {
    return request<AdminDashboard>({
      method: 'get',
      url: '/dashboard/admin',
    })
  },

  teacher() {
    return request<TeacherDashboard>({
      method: 'get',
      url: '/dashboard/teacher',
    })
  },

  student() {
    return request<StudentDashboard>({
      method: 'get',
      url: '/dashboard/student',
    })
  },

  parent(studentId?: number) {
    return request<ParentDashboard>({
      method: 'get',
      url: '/dashboard/parent',
      params: { studentId },
    })
  },
}

