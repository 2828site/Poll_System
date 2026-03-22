export function validateQuestion(question) {
  if (!question || question.trim() === '') {
    return '投票問題為必填項'
  }
  if (question.length > 200) {
    return '投票問題最多 200 字'
  }
  return null
}

export function validateOptions(options) {
  if (!options || options.length < 2) {
    return '至少需要 2 個選項'
  }
  if (options.length > 20) {
    return '最多 20 個選項'
  }
  for (const option of options) {
    if (!option.text || option.text.trim() === '') {
      return '選項文字為必填項'
    }
  }
  return null
}

export function validatePassword(password) {
  if (password && password.length < 4) {
    return '投票密碼至少 4 個字元'
  }
  return null
}
