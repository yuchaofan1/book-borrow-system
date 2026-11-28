export const readUser = () => {
  try {
    return JSON.parse(localStorage.getItem('user') || 'null')
  } catch (e) {
    localStorage.removeItem('user')
    return null
  }
}
