import { Link, useNavigate } from 'react-router-dom';
import Navbar from '../components/Navbar';
import Hero from '../components/Hero';
import Footer from '../components/Footer';
import { motion } from 'framer-motion';
import SafeImage from '../components/SafeImage';
import { CITY_IMAGES, DEFAULT_HOTEL_IMAGE } from '../utils/hotelImages';

const trendingCities = [
  { city: 'Mumbai', count: '3 hotels', delay: 0.1, lift: false },
  { city: 'Delhi', count: '3 hotels', delay: 0.2, lift: true },
  { city: 'Goa', count: '2 resorts', delay: 0.3, lift: false },
];

export default function Home() {
  const navigate = useNavigate();

  return (
    <>
      <Navbar />
      <main>
        <Hero />
        <section className="py-24 bg-white relative">
          <motion.div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
            <motion.div
              initial={{ opacity: 0, y: 20 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true }}
              transition={{ duration: 0.6 }}
            >
              <h2 className="text-3xl md:text-4xl font-bold text-slate-900 mb-4 tracking-tight">Trending in India</h2>
              <p className="text-slate-500 max-w-2xl mx-auto mb-16 text-lg">Explore luxury stays across India&apos;s most loved cities.</p>
            </motion.div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
              {trendingCities.map(({ city, count, delay, lift }) => (
                <motion.div
                  key={city}
                  initial={{ opacity: 0, y: 30 }}
                  whileInView={{ opacity: 1, y: 0 }}
                  viewport={{ once: true }}
                  transition={{ duration: 0.6, delay }}
                  className={`aspect-[4/5] rounded-[2rem] bg-slate-100 overflow-hidden relative group cursor-pointer shadow-lg ${lift ? 'md:-translate-y-8' : ''}`}
                >
                  <Link to={`/hotels?city=${encodeURIComponent(city)}`} className="block h-full">
                    <div className="absolute inset-0 bg-gradient-to-t from-black/80 via-black/20 to-transparent z-10" />
                    <SafeImage
                      src={CITY_IMAGES[city] ?? DEFAULT_HOTEL_IMAGE}
                      className="w-full h-full object-cover group-hover:scale-110 transition-transform duration-700"
                      alt={city}
                    />
                    <div className="absolute bottom-8 left-8 right-8 z-20 text-left">
                      <h3 className="text-white font-bold text-3xl mb-2">{city}</h3>
                      <p className="text-white/80 text-sm font-medium">{count}</p>
                    </div>
                  </Link>
                </motion.div>
              ))}
            </div>
          </motion.div>
        </section>

        <section className="py-24 bg-primary relative overflow-hidden">
          <div className="absolute inset-0 bg-[url('https://www.transparenttextures.com/patterns/cubes.png')] opacity-10" />
          <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 text-center relative z-10">
            <h2 className="text-3xl md:text-5xl font-bold text-white mb-6">Ready for your next adventure?</h2>
            <p className="text-primary-foreground/80 text-lg mb-10 max-w-2xl mx-auto">Join thousands of travelers who trust StayNest for their accommodation needs. Sign up today and unlock exclusive member-only deals.</p>
            <div className="flex flex-col sm:flex-row gap-4 justify-center">
              <button
                type="button"
                onClick={() => navigate('/hotels')}
                className="bg-white text-primary hover:bg-slate-50 font-bold py-4 px-8 rounded-full shadow-xl transition-all hover:-translate-y-1"
              >
                Explore Hotels
              </button>
            </div>
          </div>
        </section>
      </main>
      <Footer />
    </>
  );
}
