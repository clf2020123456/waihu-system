/**
 * 日期格式化工具
 */

/**
 * 格式化日期为 yyyy-MM-dd HH:mm:ss 格式
 * @param {Date|String} date - 日期对象或字符串
 * @returns {String} 格式化后的日期字符串
 */
export function formatDateTime(date) {
  if (!date) return '';
  
  const d = new Date(date);
  if (isNaN(d.getTime())) return '';
  
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  const hours = String(d.getHours()).padStart(2, '0');
  const minutes = String(d.getMinutes()).padStart(2, '0');
  const seconds = String(d.getSeconds()).padStart(2, '0');
  
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
}

/**
 * 截断字符串到指定长度
 * @param {String} str - 要截断的字符串
 * @param {Number} maxLength - 最大长度
 * @returns {String} 截断后的字符串
 */
export function truncateString(str, maxLength = 500) {
  if (!str) return '';
  if (str.length <= maxLength) return str;
  return str.substring(0, maxLength) + '...';
}

/**
 * 格式化错误消息
 * @param {Error|String} error - 错误对象或字符串
 * @param {Number} maxLength - 最大长度
 * @returns {String} 格式化后的错误消息
 */
export function formatErrorMessage(error, maxLength = 500) {
  let message = '';
  
  if (typeof error === 'string') {
    message = error;
  } else if (error && error.message) {
    message = error.message;
  } else if (error) {
    message = String(error);
  }
  
  return truncateString(message, maxLength);
}

