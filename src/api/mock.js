// 仅用于演示前端交互；不实现安全存储/真正的 JWT/真实文件服务。
// 此文件不应被复制到 Spring Boot 后端作为业务实现。
const STORAGE_KEY = 'flowdesk_mock_db_v1'
const clone = value => structuredClone(value)
const now = () => new Date().toISOString().slice(0, 19)
const raise = message => { throw new Error(message) }
const seeded = () => ({
  counters: { users: 4, categories: 5, tickets: 110, comments: 8 },
  users: [
    { id: 1, username: 'admin', password: '123456', realName: '系统管理员', role: 'ADMIN', enabled: true, createdAt: '2026-11-01T09:00:00' },
    { id: 2, username: 'member', password: '123456', realName: '林晓', role: 'MEMBER', enabled: true, createdAt: '2026-11-03T09:00:00' },
    { id: 3, username: 'zhang', password: '123456', realName: '张予', role: 'MEMBER', enabled: true, createdAt: '2026-11-04T09:00:00' }
  ],
  categories: [
    { id: 1, name: '账号与权限', description: '登录、权限与账号申请' },
    { id: 2, name: '设备与硬件', description: '电脑、打印机与办公设备' },
    { id: 3, name: '软件与系统', description: '办公软件与内部系统' },
    { id: 4, name: '其他支持', description: '不属于以上类别的问题' }
  ],
  tickets: [
    { id: 109, title: '企业邮箱无法接收验证码', description: '登录企业邮箱时无法收到二次验证邮件，已经检查垃圾邮件。', categoryId: 1, creatorId: 2, assigneeId: 1, priority: 'URGENT', status: 'IN_PROGRESS', dueAt: '2026-11-26T18:00:00', imageUrl: '', createdAt: '2026-11-23T10:30:00', updatedAt: '2026-11-24T09:12:00' },
    { id: 108, title: '会议室投影仪连接异常', description: 'HDMI 有信号但是会议室投影仪黑屏。', categoryId: 2, creatorId: 3, assigneeId: 2, priority: 'HIGH', status: 'OPEN', dueAt: '2026-11-27T12:00:00', imageUrl: '', createdAt: '2026-11-23T08:15:00', updatedAt: '2026-11-23T08:15:00' },
    { id: 107, title: '申请项目管理系统访问权限', description: '新入职成员需要项目系统只读访问权限。', categoryId: 1, creatorId: 2, assigneeId: 1, priority: 'MEDIUM', status: 'RESOLVED', dueAt: '2026-11-28T18:00:00', imageUrl: '', createdAt: '2026-11-20T14:00:00', updatedAt: '2026-11-22T17:00:00' },
    { id: 106, title: '测试环境接口返回 502', description: '测试环境网关间歇出现 502，请检查代理配置和服务日志。', categoryId: 3, creatorId: 3, assigneeId: 1, priority: 'URGENT', status: 'IN_PROGRESS', dueAt: '2026-11-25T11:00:00', imageUrl: '', createdAt: '2026-11-19T16:20:00', updatedAt: '2026-11-24T10:00:00' },
    { id: 105, title: '新员工笔记本初始化', description: '为新员工配置办公账号、VPN 和必要软件。', categoryId: 2, creatorId: 1, assigneeId: 3, priority: 'LOW', status: 'CLOSED', dueAt: null, imageUrl: '', createdAt: '2026-11-18T13:00:00', updatedAt: '2026-11-21T13:00:00' },
    { id: 104, title: '共享文件夹访问被拒绝', description: '团队共享目录提示无权限，希望核对访问范围。', categoryId: 1, creatorId: 2, assigneeId: 3, priority: 'HIGH', status: 'OPEN', dueAt: '2026-11-30T17:00:00', imageUrl: '', createdAt: '2026-11-16T10:30:00', updatedAt: '2026-11-16T10:30:00' },
    { id: 103, title: '工位显示器频繁闪屏', description: '显示器切换输入源后有明显的闪烁问题。', categoryId: 2, creatorId: 3, assigneeId: 2, priority: 'MEDIUM', status: 'RESOLVED', dueAt: null, imageUrl: '', createdAt: '2026-11-14T11:00:00', updatedAt: '2026-11-17T09:00:00' },
    { id: 102, title: '日历同步时间不正确', description: '共享日历的部分会议时区不一致。', categoryId: 3, creatorId: 1, assigneeId: 2, priority: 'LOW', status: 'CLOSED', dueAt: null, imageUrl: '', createdAt: '2026-11-12T15:30:00', updatedAt: '2026-11-14T11:00:00' },
    { id: 101, title: '团队 Wiki 页面无法保存', description: '编辑后点击保存偶尔会出现网络错误。', categoryId: 4, creatorId: 2, assigneeId: 1, priority: 'MEDIUM', status: 'OPEN', dueAt: null, imageUrl: '', createdAt: '2026-11-10T10:30:00', updatedAt: '2026-11-10T10:30:00' }
  ],
  comments: [
    { id: 1, ticketId: 109, userId: 2, content: '已检查垃圾邮箱，目前仍未收到邮件。', createdAt: '2026-11-23T11:00:00' },
    { id: 2, ticketId: 109, userId: 1, content: '已经联系邮件服务管理员，正在定位问题。', createdAt: '2026-11-24T09:12:00' },
    { id: 3, ticketId: 106, userId: 1, content: '正在排查 Nginx 上游连接日志。', createdAt: '2026-11-24T10:00:00' },
    { id: 4, ticketId: 108, userId: 3, content: '使用另一根 HDMI 线也无法解决。', createdAt: '2026-11-23T09:10:00' },
    { id: 5, ticketId: 107, userId: 1, content: '权限已开通，请重新登录确认。', createdAt: '2026-11-22T17:00:00' },
    { id: 6, ticketId: 101, userId: 2, content: '在 Chrome 浏览器复现。', createdAt: '2026-11-10T11:00:00' },
    { id: 7, ticketId: 105, userId: 3, content: '初始化已完成。', createdAt: '2026-11-21T13:00:00' }
  ]
})
function load() {
  try { const value = localStorage.getItem(STORAGE_KEY); if (value) return JSON.parse(value) } catch { /* reset broken demo state */ }
  const db = seeded(); save(db); return db
}
function save(db) { localStorage.setItem(STORAGE_KEY, JSON.stringify(db)) }
const publicUser = u => { if (!u) return null; const { password, ...rest } = u; return rest }
function withRelations(db, ticket) {
  return {
    ...ticket,
    categoryName: db.categories.find(x => x.id === ticket.categoryId)?.name || '未分类',
    creatorName: db.users.find(x => x.id === ticket.creatorId)?.realName || '未知用户',
    assigneeName: db.users.find(x => x.id === ticket.assigneeId)?.realName || '未指派'
  }
}
function userOf(db, token) {
  const m = /^mock-token-(\d+)$/.exec(token || '')
  const u = m && db.users.find(x => x.id === Number(m[1]) && x.enabled)
  if (!u) raise('登录已失效，请重新登录')
  return u
}
const requireAdmin = user => { if (user.role !== 'ADMIN') raise('无权限执行该操作') }
const paginate = (items, params = {}) => {
  const page = Math.max(1, Number(params.page) || 1)
  const pageSize = Math.min(100, Math.max(1, Number(params.pageSize) || 10))
  return { records: clone(items.slice((page - 1) * pageSize, page * pageSize)), total: items.length, page, pageSize }
}
const accessible = (u, t) => u.role === 'ADMIN' || t.creatorId === u.id || t.assigneeId === u.id
const validTicket = (db, data) => {
  if (!data.title?.trim() || data.title.length > 100) raise('工单标题必须为 1–100 个字符')
  if (!data.description?.trim() || data.description.length > 2000) raise('问题描述必须为 1–2000 个字符')
  if (!db.categories.some(x => x.id === Number(data.categoryId))) raise('无效工单分类')
  if (!['LOW', 'MEDIUM', 'HIGH', 'URGENT'].includes(data.priority)) raise('无效优先级')
  if (data.assigneeId != null && !db.users.some(x => x.id === Number(data.assigneeId) && x.enabled)) raise('处理人不存在或已停用')
}
export async function mockRequest({ method, url, data, params, token }) {
  await new Promise(resolve => setTimeout(resolve, 120))
  const db = load(), op = method.toLowerCase()
  if (url === '/auth/login' && op === 'post') {
    const user = db.users.find(x => x.username === data?.username && x.password === data?.password && x.enabled)
    if (!user) raise('用户名或密码错误，或账号已禁用')
    return { token: `mock-token-${user.id}`, user: publicUser(user) }
  }
  const user = userOf(db, token)
  if (url === '/auth/me' && op === 'get') return publicUser(user)
  if (url === '/users/options' && op === 'get') return clone(db.users.filter(x => x.enabled).map(x => ({ id: x.id, realName: x.realName })))
  if (url === '/users' && op === 'get') {
    requireAdmin(user)
    const keyword = (params?.keyword || '').trim().toLowerCase()
    let items = db.users.map(publicUser).filter(x => (!keyword || `${x.realName} ${x.username}`.toLowerCase().includes(keyword)) && (!params?.role || x.role === params.role))
    return paginate(items.sort((a, b) => b.id - a.id), params)
  }
  if (url === '/users' && op === 'post') {
    requireAdmin(user)
    if (!/^[a-zA-Z0-9_]{3,30}$/.test(data?.username || '')) raise('用户名长度 3–30，仅限字母、数字、下划线')
    if ((data.password || '').length < 6 || data.password.length > 72) raise('密码长度为 6–72')
    if (!data.realName?.trim() || data.realName.length > 50) raise('姓名长度为 1–50')
    if (!['ADMIN', 'MEMBER'].includes(data.role)) raise('无效角色')
    if (db.users.some(x => x.username === data.username)) raise('用户名已存在')
    const value = { id: db.counters.users++, username: data.username, password: data.password, realName: data.realName.trim(), role: data.role, enabled: true, createdAt: now() }
    db.users.push(value); save(db); return publicUser(value)
  }
  let m = url.match(/^\/users\/(\d+)\/status$/)
  if (m && op === 'patch') {
    requireAdmin(user)
    const target = db.users.find(x => x.id === Number(m[1])) || raise('用户不存在')
    if (target.id === user.id && data.enabled === false) raise('不能停用当前登录账号')
    target.enabled = Boolean(data.enabled); save(db); return null
  }
  if (url === '/categories' && op === 'get') return clone(db.categories)
  if (url === '/categories' && op === 'post') {
    requireAdmin(user)
    const name = data?.name?.trim()
    if (!name || name.length > 40) raise('分类名称需为 1–40 字')
    if (db.categories.some(x => x.name === name)) raise('分类已存在')
    const value = { id: db.counters.categories++, name, description: (data.description || '').trim() }
    db.categories.push(value); save(db); return clone(value)
  }
  m = url.match(/^\/categories\/(\d+)$/)
  if (m) {
    requireAdmin(user)
    const id = Number(m[1]); const value = db.categories.find(x => x.id === id) || raise('分类不存在')
    if (op === 'delete') {
      if (db.tickets.some(x => x.categoryId === id)) raise('分类下存在工单，不允许删除')
      db.categories = db.categories.filter(x => x.id !== id); save(db); return null
    }
    if (op === 'put') {
      const name = data?.name?.trim()
      if (!name || name.length > 40) raise('分类名称需为 1–40 字')
      if (db.categories.some(x => x.name === name && x.id !== id)) raise('分类已存在')
      value.name = name; value.description = (data.description || '').trim(); save(db); return clone(value)
    }
  }
  if (url === '/dashboard/summary' && op === 'get') {
    const list = db.tickets.filter(t => accessible(user, t))
    return {
      total: list.length, open: list.filter(x => x.status === 'OPEN').length,
      inProgress: list.filter(x => x.status === 'IN_PROGRESS').length,
      resolved: list.filter(x => x.status === 'RESOLVED').length,
      closed: list.filter(x => x.status === 'CLOSED').length,
      urgent: list.filter(x => x.priority === 'URGENT' && x.status !== 'CLOSED').length,
      byCategory: db.categories.map(c => ({ name: c.name, count: list.filter(t => t.categoryId === c.id).length })),
      recentTickets: clone(list.sort((a,b) => b.id - a.id).slice(0, 5).map(t => withRelations(db,t)))
    }
  }
  if (url === '/tickets' && op === 'get') {
    const q = params || {}; const keyword = (q.keyword || '').trim().toLowerCase()
    const items = db.tickets.filter(t => accessible(user, t))
      .filter(t => !keyword || `${t.title} ${t.description}`.toLowerCase().includes(keyword))
      .filter(t => !q.status || t.status === q.status)
      .filter(t => !q.priority || t.priority === q.priority)
      .filter(t => !q.categoryId || t.categoryId === Number(q.categoryId))
      .filter(t => !q.assigneeId || t.assigneeId === Number(q.assigneeId))
      .sort((a,b) => b.id - a.id).map(t => withRelations(db,t))
    return paginate(items, params)
  }
  if (url === '/tickets' && op === 'post') {
    validTicket(db, data)
    const value = { id: db.counters.tickets++, title: data.title.trim(), description: data.description.trim(), categoryId: Number(data.categoryId), creatorId: user.id, assigneeId: data.assigneeId ? Number(data.assigneeId) : null, priority: data.priority, status: 'OPEN', dueAt: data.dueAt || null, imageUrl: data.imageUrl || '', createdAt: now(), updatedAt: now() }
    db.tickets.push(value); save(db); return withRelations(db, value)
  }
  if (url === '/files/upload' && op === 'post') {
    if (!data?.type?.match(/^image\/(png|jpeg|webp)$/) || data.size > 2 * 1024 * 1024) raise('只支持 JPG/PNG/WebP 图片，最大 2MB')
    // Mock 下存储成 data URL。浏览器限制使其不等同于真实服务器文件上传。
    const base64 = await new Promise((resolve, reject) => {
      const reader = new FileReader(); reader.onload = () => resolve(reader.result); reader.onerror = reject; reader.readAsDataURL(data)
    })
    return { url: base64, originalName: data.name }
  }
  m = url.match(/^\/tickets\/(\d+)\/comments(?:\/(\d+))?$/)
  if (m) {
    const tid = Number(m[1]), ticket = db.tickets.find(x => x.id === tid) || raise('工单不存在')
    if (!accessible(user, ticket)) raise('无权访问该工单')
    if (op === 'get' && !m[2]) return clone(db.comments.filter(x => x.ticketId === tid).map(c => ({ ...c, userName: db.users.find(x => x.id === c.userId)?.realName || '用户' })))
    if (op === 'post' && !m[2]) {
      if (!data?.content?.trim() || data.content.length > 1000) raise('评论长度需要 1–1000 字')
      const c = { id: db.counters.comments++, ticketId: tid, userId: user.id, content: data.content.trim(), createdAt: now() }
      db.comments.push(c); ticket.updatedAt = now(); save(db); return { ...clone(c), userName: user.realName }
    }
    if (op === 'delete' && m[2]) {
      const c = db.comments.find(x => x.id === Number(m[2]) && x.ticketId === tid) || raise('评论不存在')
      if (user.role !== 'ADMIN' && c.userId !== user.id) raise('不能删除其他人的评论')
      db.comments = db.comments.filter(x => x.id !== c.id); save(db); return null
    }
  }
  m = url.match(/^\/tickets\/(\d+)(?:\/status)?$/)
  if (m) {
    const tid = Number(m[1]), ticket = db.tickets.find(x => x.id === tid) || raise('工单不存在')
    if (!accessible(user, ticket)) raise('无权操作该工单')
    if (op === 'get') return clone(withRelations(db, ticket))
    if (op === 'put' && !url.endsWith('/status')) {
      if (!(user.role === 'ADMIN' || ticket.creatorId === user.id)) raise('仅管理员或创建人可以编辑工单')
      validTicket(db, data)
      Object.assign(ticket, { title: data.title.trim(), description: data.description.trim(), categoryId: Number(data.categoryId), assigneeId: data.assigneeId ? Number(data.assigneeId) : null, priority: data.priority, dueAt: data.dueAt || null, imageUrl: data.imageUrl || '', updatedAt: now() })
      save(db); return withRelations(db,ticket)
    }
    if (op === 'patch' && url.endsWith('/status')) {
      if (!['OPEN','IN_PROGRESS','RESOLVED','CLOSED'].includes(data?.status)) raise('无效工单状态')
      ticket.status = data.status; ticket.updatedAt = now(); save(db); return withRelations(db,ticket)
    }
    if (op === 'delete' && !url.endsWith('/status')) {
      requireAdmin(user); db.tickets = db.tickets.filter(x => x.id !== tid); db.comments = db.comments.filter(x => x.ticketId !== tid); save(db); return null
    }
  }
  raise(`Mock 未实现的接口: ${method.toUpperCase()} ${url}`)
}
