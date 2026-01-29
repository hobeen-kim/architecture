const KEYS = {
  userId: 'ktx.userId',
  userToken: 'ktx.userToken',
  activeToken: 'ktx.activeToken',
} as const;

export const storage = {
  getUserId(): string | null {
    return localStorage.getItem(KEYS.userId);
  },
  setUserId(value: string) {
    localStorage.setItem(KEYS.userId, value);
  },
  getUserToken(): string | null {
    return localStorage.getItem(KEYS.userToken);
  },
  setUserToken(value: string) {
    localStorage.setItem(KEYS.userToken, value);
  },
  getActiveToken(): string | null {
    return localStorage.getItem(KEYS.activeToken);
  },
  setActiveToken(value: string) {
    localStorage.setItem(KEYS.activeToken, value);
  },
  clearAll() {
    localStorage.removeItem(KEYS.userId);
    localStorage.removeItem(KEYS.userToken);
    localStorage.removeItem(KEYS.activeToken);
  },
};
