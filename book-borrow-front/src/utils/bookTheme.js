const palettes = ['cover-teal', 'cover-wine', 'cover-gold', 'cover-umber']

export const coverClass = (category = '', id = 0) => {
  const text = String(category)
  if (text.includes('计算机') || text.includes('技术')) return 'cover-teal'
  if (text.includes('文学') || text.includes('小说')) return 'cover-wine'
  if (text.includes('历史') || text.includes('传记')) return 'cover-gold'
  if (text.includes('未分类') || !text) {
    const index = Math.abs(Number(id) || 0) % palettes.length
    return palettes[index]
  }
  return 'cover-umber'
}

export const bookGlyph = (name = '') => {
  const text = String(name).trim()
  return text ? text.charAt(0) : '书'
}
