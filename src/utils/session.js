const KEY = 'flowdesk_session'
export const getSession = () => { try { return JSON.parse(localStorage.getItem(KEY) || 'null') } catch { return null } }
export const setSession = (value) => localStorage.setItem(KEY, JSON.stringify(value))
export const clearSession = () => localStorage.removeItem(KEY)
export const isAdmin = () => getSession()?.user?.role === 'ADMIN'
