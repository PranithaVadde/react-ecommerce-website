import { BrowserRouter, Routes, Route } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import { CartProvider } from './context/CartContext'
import Header from './components/Header'
import Footer from './components/Footer'
import ProtectedRoute from './components/ProtectedRoute'

import HomePage from './pages/HomePage'
import ShopPage from './pages/ShopPage'
import ProductDetailPage from './pages/ProductDetailPage'
import CartPage from './pages/CartPage'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import CheckoutPage from './pages/CheckoutPage'
import OrderHistoryPage from './pages/OrderHistoryPage'
import OrderDetailPage from './pages/OrderDetailPage'
import ProfilePage from './pages/ProfilePage'
import ProductManagementPage from './pages/ProductManagementPage'
import EditProductPage from './pages/EditProductPage'
import OrderManagementPage from './pages/OrderManagementPage'
import AboutPage from './pages/AboutPage'
import ContactPage from './pages/ContactPage'
import ThankYouPage from './pages/ThankYouPage'

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <CartProvider>
          <Header />
          <Routes>
            <Route path="/" element={<HomePage />} />
            <Route path="/shop" element={<ShopPage />} />
            <Route path="/product/:id" element={<ProductDetailPage />} />
            <Route path="/cart" element={<CartPage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route path="/about" element={<AboutPage />} />
            <Route path="/contact" element={<ContactPage />} />

            <Route path="/checkout" element={
              <ProtectedRoute><CheckoutPage /></ProtectedRoute>
            } />
            <Route path="/order-history" element={
              <ProtectedRoute><OrderHistoryPage /></ProtectedRoute>
            } />
            <Route path="/order-detail/:id" element={
              <ProtectedRoute><OrderDetailPage /></ProtectedRoute>
            } />
            <Route path="/profile" element={
              <ProtectedRoute><ProfilePage /></ProtectedRoute>
            } />
            <Route path="/thankyou" element={
              <ProtectedRoute><ThankYouPage /></ProtectedRoute>
            } />
            <Route path="/product-management" element={
              <ProtectedRoute requireSeller><ProductManagementPage /></ProtectedRoute>
            } />
            <Route path="/edit-product/:id" element={
              <ProtectedRoute requireSeller><EditProductPage /></ProtectedRoute>
            } />
            <Route path="/order-management" element={
              <ProtectedRoute requireSeller><OrderManagementPage /></ProtectedRoute>
            } />
          </Routes>
          <Footer />
        </CartProvider>
      </AuthProvider>
    </BrowserRouter>
  )
}
