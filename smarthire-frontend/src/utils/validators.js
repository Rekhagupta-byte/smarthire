export function isValidEmail(email) {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test((email || '').trim());
}

export function isStrongPassword(password) {
  return /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}$/.test(password || '');
}

export function validatePdfFile(file) {
  if (!file) {
    return 'Please select a PDF file.';
  }
  if (!file.name.toLowerCase().endsWith('.pdf')) {
    return 'Only .pdf files are supported.';
  }
  if (file.size > 5 * 1024 * 1024) {
    return 'Resume file size must not exceed 5MB.';
  }
  return null;
}
