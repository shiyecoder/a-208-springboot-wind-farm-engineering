function isAbsoluteUrl(value) {
  return /^https?:\/\//i.test(value) || value.startsWith('data:')
}

export function resolveUploadUrl(value) {
  if (!value) return ''
  if (isAbsoluteUrl(value)) return value
  if (value.startsWith('/uploads/')) return value
  if (value.startsWith('uploads/')) return `/${value}`
  return `/uploads/${value.replace(/^\/+/, '')}`
}

export function normalizeUploadPath(value) {
  if (!value) return ''
  if (isAbsoluteUrl(value)) {
    try {
      return normalizeUploadPath(new URL(value).pathname)
    } catch {
      return value
    }
  }

  const matchedPath = value.match(/\/uploads\/.+$/)
  if (matchedPath) return matchedPath[0]
  if (value.startsWith('/uploads/')) return value
  if (value.startsWith('uploads/')) return `/${value}`
  return `/uploads/${value.replace(/^\/+/, '')}`
}