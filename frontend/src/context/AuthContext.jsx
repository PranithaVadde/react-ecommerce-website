import { createContext, useContext, useState, useEffect } from 'react'
import { getMe } from '../services/authService'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [account, setAccount] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    getMe()
      .then(res => setAccount(res.data))
      .catch(() => setAccount(null))
      .finally(() => setLoading(false))
  }, [])

  const login = (accountData) => setAccount(accountData)
  const logout = () => setAccount(null)

  return (
    <AuthContext.Provider value={{
      account,
      loading,
      login,
      logout,
      isLoggedIn: !!account,
      isSeller: account?.isSeller === 1,
      isAdmin: account?.isAdmin === 1,
    }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
