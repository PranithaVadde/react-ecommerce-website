import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { useCart } from '../context/CartContext'
import { logout as apiLogout } from '../services/authService'

export default function Header() {
  const { account, isLoggedIn, isSeller, isAdmin, logout } = useAuth()
  const { cartProducts } = useCart()
  const navigate = useNavigate()
  const [keyword, setKeyword] = useState('')

  const handleLogout = async () => {
    await apiLogout()
    logout()
    navigate('/')
  }

  const handleSearch = (e) => {
    e.preventDefault()
    if (keyword.trim()) navigate(`/shop?keyword=${encodeURIComponent(keyword.trim())}`)
  }

  return (
    <header className="site-navbar" role="banner">
      <div className="site-navbar-top">
        <div className="container">
          <div className="row align-items-center">
            <div className="col-6 col-md-4 order-2 order-md-1 site-search-icon text-left">
              <form onSubmit={handleSearch} className="site-block-top-search">
                <span className="icon icon-search2"></span>
                <input
                  value={keyword}
                  onChange={e => setKeyword(e.target.value)}
                  type="text"
                  className="form-control border-0"
                  placeholder="Search"
                />
              </form>
            </div>
            <div className="col-12 mb-3 mb-md-0 col-md-4 order-1 order-md-2 text-center">
              <div className="site-logo">
                <Link to="/" className="js-logo-clone">Shoppers</Link>
              </div>
            </div>
            <div className="col-6 col-md-4 order-3 order-md-3 text-right">
              <div className="site-top-icons">
                <ul>
                  {isLoggedIn ? (
                    <li className="dropdown">
                      <img
                        className="icon"
                        src={account.base64Image ? `data:image/jpg;base64,${account.base64Image}` : '/static/images/blank_avatar.png'}
                        id="dropdownMenuReference"
                        data-toggle="dropdown"
                        alt="avatar"
                        style={{ width: '1.5em', borderRadius: '50%', marginRight: 10, marginBottom: 10, cursor: 'pointer' }}
                      />
                      <div className="dropdown-menu" aria-labelledby="dropdownMenuReference">
                        <Link className="dropdown-item" to="/profile">Your profile</Link>
                        <button className="dropdown-item" onClick={handleLogout}>Logout</button>
                      </div>
                    </li>
                  ) : (
                    <li><Link to="/login"><span className="icon icon-person"></span></Link></li>
                  )}
                  <li>
                    <Link to="/cart" className="site-cart">
                      <span className="icon icon-shopping_cart"></span>
                      {cartProducts.length > 0 && <span className="count">{cartProducts.length}</span>}
                    </Link>
                  </li>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </div>

      <nav className="site-navigation text-right text-md-center" role="navigation">
        <div className="container">
          <ul className="site-menu js-clone-nav d-none d-md-block" style={{ padding: 0 }}>
            <li><Link to="/">Home</Link></li>
            <li><Link to="/about">About</Link></li>
            <li><Link to="/shop">Shop</Link></li>
            <li><Link to="/contact">Contact</Link></li>
            {isLoggedIn && <li><Link to="/order-history">Orders history</Link></li>}
            {isSeller && <>
              <li><Link to="/product-management">Products management</Link></li>
              <li><Link to="/order-management">Orders management</Link></li>
            </>}
            {isAdmin && <li><Link to="#">Website management</Link></li>}
          </ul>
        </div>
      </nav>
    </header>
  )
}
