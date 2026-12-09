import { useEffect, useMemo, useState } from 'react';
import { Activity, ArrowRight, Bolt, CheckCircle2, Clock3, Package, ShieldCheck, ShoppingBag, Zap } from 'lucide-react';

const API = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
const DEMO_PRODUCTS = [
  { id: '22222222-2222-2222-2222-222222222222', name: 'Pulse ANC Headphones', category: 'AUDIO / DROP 001', price: 2499, original: 4999, stock: 24, color: 'violet', emoji: '🎧' },
  { id: '33333333-3333-3333-3333-333333333333', name: 'Nova Smartwatch', category: 'WEARABLES / DROP 002', price: 1899, original: 3499, stock: 12, color: 'orange', emoji: '⌚' },
  { id: '44444444-4444-4444-4444-444444444444', name: 'Arc Mechanical Keyboard', category: 'DESK SETUP / DROP 003', price: 3299, original: 5999, stock: 8, color: 'blue', emoji: '⌨️' }
];

export default function App() {
  const [products, setProducts] = useState(DEMO_PRODUCTS);
  const [seconds, setSeconds] = useState(14 * 60 + 32);
  const [notice, setNotice] = useState('');
  const [busy, setBusy] = useState('');
  const [apiState, setApiState] = useState('Demo mode');

  useEffect(() => {
    const timer = setInterval(() => setSeconds(s => s > 0 ? s - 1 : 14 * 60 + 32), 1000);
    return () => clearInterval(timer);
  }, []);

  const clock = useMemo(() => `${String(Math.floor(seconds / 60)).padStart(2, '0')}:${String(seconds % 60).padStart(2, '0')}`, [seconds]);

  async function buy(product) {
    setBusy(product.id);
    setNotice('');
    const customerId = localStorage.getItem('flashsalex-customer') || crypto.randomUUID();
    localStorage.setItem('flashsalex-customer', customerId);
    const idempotencyKey = crypto.randomUUID();
    let reservationCreated = false;
    try {
      const reservation = await fetch(`${API}/api/v1/inventory/${product.id}/reservations`, {
        method: 'POST', headers: { 'Content-Type': 'application/json', 'Idempotency-Key': idempotencyKey },
        body: JSON.stringify({ quantity: 1 })
      });
      if (!reservation.ok) throw new Error((await reservation.json()).message || 'Reservation failed');
      reservationCreated = true;

      const order = await fetch(`${API}/api/v1/orders`, {
        method: 'POST', headers: { 'Content-Type': 'application/json', 'Idempotency-Key': idempotencyKey },
        body: JSON.stringify({ customerId, productId: product.id, quantity: 1 })
      });
      if (!order.ok) {
        const errorBody = await order.json().catch(() => ({}));
        throw new Error(errorBody.message || 'Order could not be created');
      }
      const result = await order.json();
      setNotice(`Order ${result.orderId} created. Payment status: pending.`);
      setApiState('Connected to API');
      setProducts(current => current.map(p => p.id === product.id ? { ...p, stock: Math.max(0, p.stock - 1) } : p));
    } catch (e) {
      if (reservationCreated) {
        try {
          const release = await fetch(`${API}/api/v1/inventory/${product.id}/reservations/${idempotencyKey}/release`, { method: 'POST' });
          if (!release.ok) throw new Error('Release endpoint returned an error');
          setNotice(`Order creation failed; reserved stock was released. ${e.message}`);
        } catch {
          setNotice(`Order creation failed and automatic stock release could not be confirmed. Please retry safely. ${e.message}`);
        }
      } else {
        setNotice(`${e.message}. Showing demo catalogue; start the backend stack to place a real order.`);
      }
    } finally { setBusy(''); }
  }

  return <div className="app-shell">
    <nav className="nav"><a className="brand" href="#"><span className="brand-mark"><Bolt size={20}/></span>flashsale<span>x</span></a><div className="nav-links"><a href="#drops">Live drops</a><a href="#how">How it works</a></div><div className="nav-right"><span className="live-pill"><i/> LIVE NOW</span><button className="bag-button"><ShoppingBag size={17}/> <span>0</span></button></div></nav>
    <main>
      <section className="hero">
        <div className="hero-copy"><div className="eyebrow"><span/> THE DROP IS LIVE <span className="eyebrow-line"/></div><h1>Big deals.<br/><em>Small window.</em></h1><p>Limited quantities. Serious upgrades. When the timer hits zero, these prices disappear.</p><div className="hero-actions"><a className="primary-button" href="#drops">Shop the drop <ArrowRight size={17}/></a><span className="secure"><ShieldCheck size={15}/> Secure checkout</span></div></div>
        <div className="hero-panel"><div className="panel-top"><span><Activity size={14}/> NEXT DROP ENDS IN</span><span className="live-dot">● LIVE</span></div><div className="countdown">{clock.split(':').map((v,i)=><div className="time-box" key={i}><strong>{v}</strong><small>{i===0?'MIN':'SEC'}</small></div>).reduce((a,b,i)=>i===0?[b]:[...a,<b key="colon" className="colon">:</b>,b],[])}</div><div className="panel-bottom"><span><Package size={15}/> 3 exclusive drops</span><span>First come, first served</span></div><div className="orbit orbit-one"/><div className="orbit orbit-two"/></div>
      </section>
      <section className="ticker"><span>⚡ FLASH DEALS</span><b>✳</b><span>LIMITED STOCK</span><b>✳</b><span>NO SECOND CHANCES</span><b>✳</b><span>⚡ FLASH DEALS</span><b>✳</b><span>LIMITED STOCK</span></section>
      <section id="drops" className="drops-section"><div className="section-heading"><div><div className="eyebrow">CURATED FOR THE QUICK</div><h2>Today’s <em>hot drops.</em></h2></div><div className="api-status"><i/> {apiState}</div></div><div className="product-grid">{products.map((p,i)=><article className="product-card" key={p.id}><div className={`product-art ${p.color}`}><span className="drop-number">0{i+1} / DROP</span><span className="product-emoji">{p.emoji}</span><span className="discount">{Math.round((1-p.price/p.original)*100)}% OFF</span></div><div className="product-info"><div className="product-category">{p.category}</div><h3>{p.name}</h3><div className="price-row"><strong>₹{p.price.toLocaleString('en-IN')}</strong><del>₹{p.original.toLocaleString('en-IN')}</del></div><div className="stock-row"><span>{p.stock} left</span><span className="stock-track"><i style={{width:`${p.stock/24*100}%`}}/></span></div><button className="buy-button" disabled={p.stock===0||busy===p.id} onClick={()=>buy(p)}>{busy===p.id?'Reserving...':p.stock===0?'Sold out':'Grab this deal'} <ArrowRight size={16}/></button></div></article>)}</div>{notice&&<div className="notice"><CheckCircle2 size={17}/>{notice}</div>}</section>
      <section id="how" className="how-section"><div><div className="eyebrow">FAST, FAIR, FRICTIONLESS</div><h2>One tap.<br/><em>Stock secured.</em></h2></div><div className="how-steps"><div><span>01</span><div><b>Pick your drop</b><p>Explore limited-run products at flash prices.</p></div></div><div><span>02</span><div><b>Reserve instantly</b><p>Atomic inventory reservation keeps the sale fair.</p></div></div><div><span>03</span><div><b>Follow your order</b><p>Event-driven updates move your order through payment.</p></div></div></div></section>
    </main><footer><a className="brand" href="#"><span className="brand-mark"><Bolt size={18}/></span>flashsale<span>x</span></a><span>BUILT FOR THE RUSH. POWERED BY DISTRIBUTED SYSTEMS.</span><span>© 2026 FLASHSALEX</span></footer>
  </div>;
}