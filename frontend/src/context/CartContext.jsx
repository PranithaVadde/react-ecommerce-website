import { createContext, useContext, useState } from 'react'
import { getCart, addToCart as apiAdd, removeFromCart as apiRemove } from '../services/cartService'

const CartContext = createContext(null)

export function CartProvider({ children }) {
  const [cartProducts, setCartProducts] = useState([])
  const [totalPrice, setTotalPrice] = useState(0)

  const fetchCart = async () => {
    try {
      const res = await getCart()
      setCartProducts(res.data.cartProducts)
      setTotalPrice(res.data.totalPrice)
    } catch {
      setCartProducts([])
      setTotalPrice(0)
    }
  }

  const addToCart = async (productId, quantity) => {
    const res = await apiAdd(productId, quantity)
    setCartProducts(res.data.cartProducts)
    setTotalPrice(res.data.totalPrice)
  }

  const removeFromCart = async (productId) => {
    const res = await apiRemove(productId)
    setCartProducts(res.data.cartProducts)
    setTotalPrice(res.data.totalPrice)
  }

  const clearCart = () => {
    setCartProducts([])
    setTotalPrice(0)
  }

  return (
    <CartContext.Provider value={{ cartProducts, totalPrice, fetchCart, addToCart, removeFromCart, clearCart }}>
      {children}
    </CartContext.Provider>
  )
}

export const useCart = () => useContext(CartContext)
