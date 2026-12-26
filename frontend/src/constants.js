/** 全局字典，与后端 DictUtil 保持一致 */

export const ROLE_NAME = {
  ADMIN: '系统管理员',
  STAFF: '饭堂员工',
  COURIER: '配送员',
  ELDER: '长者本人',
  FAMILY: '长者家属'
}

export const MEAL_TYPES = [
  { value: 'BREAKFAST', label: '早餐', icon: '🥣' },
  { value: 'LUNCH', label: '午餐', icon: '🍚' },
  { value: 'DINNER', label: '晚餐', icon: '🥗' }
]

export const MEAL_TYPE_NAME = MEAL_TYPES.reduce((acc, item) => {
  acc[item.value] = item.label
  return acc
}, {})

export const ORDER_STATUS = {
  PENDING: { label: '待接单', type: 'warning' },
  ACCEPTED: { label: '已接单', type: 'primary' },
  DELIVERING: { label: '配送中', type: 'primary' },
  COMPLETED: { label: '已完成', type: 'success' },
  CANCELLED: { label: '已取消', type: 'info' }
}

export const DELIVERY_TYPES = [
  { value: 'DINE_IN', label: '堂食自取', desc: '到饭堂凭取餐码取餐' },
  { value: 'DELIVERY', label: '送餐上门', desc: '配送费 2 元，送到家门口' }
]

export const HEALTH_TAGS = ['普通', '低盐', '软食', '控糖']

export const SUBSIDY_TYPES = [
  { value: 'NONE', label: '无补贴' },
  { value: 'A类', label: 'A 类（每餐补 6 元）' },
  { value: 'B类', label: 'B 类（每餐补 4 元）' }
]

export const SUIT_TAGS = ['普通', '低盐', '软食', '控糖']
