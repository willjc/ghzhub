import request from '@/utils/request'

// 获取管理后台款项提醒配置
export function getPaymentReminder() {
  return request({
    url: '/system/payment-reminder',
    method: 'get',
    silent: true
  })
}
