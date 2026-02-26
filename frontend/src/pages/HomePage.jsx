import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getProducts } from '../services/productService'
import ProductCard from '../components/ProductCard'

export default function HomePage() {
  const [products, setProducts] = useState([])

  useEffect(() => {
    getProducts(1).then(res => setProducts(res.data.products.slice(0, 5)))
  }, [])

  return (
    <div>
      {/* Hero */}
      <div className="site-blocks-cover overlay" style={{ backgroundImage: 'url(/static/images/hero_1.jpg)' }}>
        <div className="container">
          <div className="row align-items-center justify-content-center text-center">
            <div className="col-md-8">
              <h1 className="text-white font-weight-light mb-5 text-uppercase letter-spacing">Finding Your Perfect Shoes</h1>
              <p><Link to="/shop" className="btn btn-primary py-3 px-5 text-white">Shop now</Link></p>
            </div>
          </div>
        </div>
      </div>

      {/* Featured Products */}
      <div className="site-section">
        <div className="container">
          <div className="row mb-5 justify-content-center">
            <div className="col-md-7 text-center">
              <h2 className="section-title mb-3">Featured Products</h2>
            </div>
          </div>
          <div className="row">
            {products.map(p => <ProductCard key={p.id} product={p} />)}
          </div>
          <div className="text-center mt-4">
            <Link to="/shop" className="btn btn-primary py-3 px-5">View All Products</Link>
          </div>
        </div>
      </div>

      {/* Features */}
      <div className="site-section site-blocks-1 backgroup-se2 border-top">
        <div className="container">
          <div className="row">
            {[
              { icon: 'icon-truck2', title: 'Free Shipping', text: 'On all orders over $50' },
              { icon: 'icon-refresh2', title: 'Free Returns', text: '30-day return policy' },
              { icon: 'icon-question3', title: '24/7 Support', text: 'We are here to help' },
            ].map((f, i) => (
              <div key={i} className="col-md-6 col-lg-4 d-lg-flex mb-4 mb-lg-0 pl-4">
                <div className="icon mr-4 align-self-start">
                  <span className={`text-primary ${f.icon}`}></span>
                </div>
                <div className="text">
                  <h2 className="text-uppercase">{f.title}</h2>
                  <p>{f.text}</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}
