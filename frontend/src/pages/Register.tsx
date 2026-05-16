import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import * as z from 'zod';
import { motion } from 'framer-motion';
import { Link, useNavigate } from 'react-router-dom';
import { Loader2, UserPlus } from 'lucide-react';
import { toast } from 'sonner';
import { api } from '../services/api';
import { useAuthStore } from '../store/useAuthStore';
import { getApiErrorMessage } from '../lib/apiError';
import { normalizeAuthUser, type AuthResponsePayload } from '../lib/auth';

const registerSchema = z.object({
  name: z.string().min(2, 'Name must be at least 2 characters'),
  email: z.string().email('Please enter a valid email address'),
  password: z.string().min(6, 'Password must be at least 6 characters'),
});

type RegisterFormValues = z.infer<typeof registerSchema>;

export default function Register() {
  const navigate = useNavigate();
  const setAuth = useAuthStore((state) => state.setAuth);
  const [isLoading, setIsLoading] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<RegisterFormValues>({
    resolver: zodResolver(registerSchema),
  });

  const onSubmit = async (data: RegisterFormValues) => {
    setIsLoading(true);
    try {
      const response = await api.post<AuthResponsePayload>('/auth/register', data);
      const { token, user } = response.data;
      if (!token || !user) {
        throw new Error('Invalid response from server');
      }
      setAuth(normalizeAuthUser(user), token);
      toast.success('Account created successfully!');
      navigate('/');
    } catch (error: unknown) {
      toast.error(getApiErrorMessage(error, 'Failed to register. Please try again.'));
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-secondary/30 relative overflow-hidden">
      {/* Background decoration */}
      <div className="absolute top-0 left-0 w-full h-full overflow-hidden z-0">
        <div className="absolute bottom-[-20%] left-[-10%] w-[500px] h-[500px] bg-primary/20 rounded-full blur-[100px] opacity-60 animate-pulse"></div>
        <div className="absolute top-[-10%] right-[-10%] w-[400px] h-[400px] bg-accent/20 rounded-full blur-[80px] opacity-60 animate-pulse" style={{ animationDelay: '3s' }}></div>
      </div>

      <motion.div 
        initial={{ opacity: 0, scale: 0.95 }}
        animate={{ opacity: 1, scale: 1 }}
        transition={{ duration: 0.4 }}
        className="w-full max-w-md z-10 mx-4"
      >
        <div className="bg-white/80 backdrop-blur-xl rounded-3xl shadow-2xl p-8 border border-white/20">
          <div className="flex justify-center mb-6">
            <div className="w-16 h-16 bg-gradient-to-br from-primary to-rose-400 rounded-2xl flex items-center justify-center text-white shadow-lg shadow-primary/30 transform -rotate-6 transition-transform hover:rotate-0 duration-300 cursor-pointer" onClick={() => navigate('/')}>
              <UserPlus size={30} strokeWidth={2.5} />
            </div>
          </div>
          
          <h2 className="text-3xl font-bold text-center text-slate-800 mb-2 font-sans tracking-tight">Create Account</h2>
          <p className="text-center text-slate-500 mb-8">Join StayNest for the best hotel deals</p>

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Full Name</label>
              <input 
                {...register('name')}
                className={`w-full px-4 py-3 rounded-xl border ${errors.name ? 'border-primary' : 'border-slate-200'} focus:border-primary focus:ring-2 focus:ring-primary/20 outline-none transition-all bg-white/50`}
                placeholder="John Doe"
              />
              {errors.name && <p className="text-primary text-xs mt-1 font-medium">{errors.name.message}</p>}
            </div>

            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Email Address</label>
              <input 
                {...register('email')}
                className={`w-full px-4 py-3 rounded-xl border ${errors.email ? 'border-primary' : 'border-slate-200'} focus:border-primary focus:ring-2 focus:ring-primary/20 outline-none transition-all bg-white/50`}
                placeholder="hello@example.com"
              />
              {errors.email && <p className="text-primary text-xs mt-1 font-medium">{errors.email.message}</p>}
            </div>

            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Password</label>
              <input 
                {...register('password')}
                type="password"
                className={`w-full px-4 py-3 rounded-xl border ${errors.password ? 'border-primary' : 'border-slate-200'} focus:border-primary focus:ring-2 focus:ring-primary/20 outline-none transition-all bg-white/50`}
                placeholder="••••••••"
              />
              {errors.password && <p className="text-primary text-xs mt-1 font-medium">{errors.password.message}</p>}
            </div>

            <button 
              type="submit" 
              disabled={isLoading}
              className="w-full bg-slate-900 hover:bg-slate-800 text-white font-semibold py-3.5 rounded-xl shadow-lg shadow-slate-900/20 transition-all flex items-center justify-center disabled:opacity-70 disabled:cursor-not-allowed mt-2"
            >
              {isLoading ? (
                <Loader2 className="animate-spin mr-2" size={20} />
              ) : (
                'Sign Up'
              )}
            </button>
          </form>

          <div className="mt-8 text-center text-sm text-slate-500">
            Already have an account?{' '}
            <Link to="/login" className="text-slate-900 font-semibold hover:underline">
              Log in instead
            </Link>
          </div>
        </div>
      </motion.div>
    </div>
  );
}
