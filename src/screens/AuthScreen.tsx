import React, { useEffect, useState } from 'react';
import {
  AtSign,
  Eye,
  EyeOff,
  Loader2,
  Lock,
  LogOut,
  Mail,
  MailCheck,
  RefreshCw,
  User,
} from 'lucide-react';
import { LanguageMenu } from '../components/LanguagePicker';
import { useI18n } from '../i18n/LanguageContext';

interface AuthScreenProps {
  mode: 'loading' | 'signin' | 'verify-email' | 'onboarding';
  initialName?: string;
  initialUsername?: string;
  userEmail?: string;
  busy: boolean;
  errorMessage: string | null;
  onClearError: () => void;
  onGoogleSignIn: () => void;
  onEmailSignUp: (name: string, username: string, email: string, password: string) => void;
  onEmailSignIn: (email: string, password: string) => void;
  onResendVerification: () => void;
  onCheckVerification: () => void;
  onCompleteOnboarding: (name: string, username: string) => void;
  onSignOut: () => void;
}

export const AuthScreen: React.FC<AuthScreenProps> = ({
  mode,
  initialName = '',
  initialUsername = '',
  userEmail = '',
  busy,
  errorMessage,
  onClearError,
  onGoogleSignIn,
  onEmailSignUp,
  onEmailSignIn,
  onResendVerification,
  onCheckVerification,
  onCompleteOnboarding,
  onSignOut,
}) => {
  const { t } = useI18n();
  const [isSignUp, setIsSignUp] = useState(true);
  const [name, setName] = useState(initialName);
  const [username, setUsername] = useState(initialUsername);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [passwordVisible, setPasswordVisible] = useState(false);

  useEffect(() => {
    if (mode === 'onboarding') {
      if (initialName && !name) setName(initialName);
      if (initialUsername && !username) {
        setUsername(initialUsername);
      } else if (!username && initialName) {
        setUsername(
          initialName
            .toLowerCase()
            .replace(/[^a-z0-9._]+/g, '.')
            .replace(/^\.+|\.+$/g, '')
            .slice(0, 18)
        );
      }
    }
  }, [mode, initialName, initialUsername]);

  const handleAuthSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (isSignUp) {
      onEmailSignUp(name, username, email, password);
    } else {
      onEmailSignIn(email, password);
    }
  };

  const handleOnboardingSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onCompleteOnboarding(name, username);
  };

  return (
    <div className="relative h-full w-full bg-matte-black overflow-y-auto flex items-center justify-center p-5">
      <div className="absolute top-4 end-4 z-20">
        <LanguageMenu />
      </div>
      <div className="w-full max-w-[420px] flex flex-col items-center py-6">
        <div className="w-[72px] h-[72px] rounded-[22px] overflow-hidden border border-subtle-border shadow-xl bg-charcoal-surface mb-4">
          <img
            src="/src/assets/images/img_app_icon_fg.jpg"
            alt="Textit"
            className="w-full h-full object-cover"
          />
        </div>

        <h1 className="text-[30px] leading-tight font-bold tracking-tight text-ink-primary">
          Textit
        </h1>

        {mode === 'loading' ? (
          <div className="mt-6 flex items-center gap-2.5 text-ink-secondary text-[14px]">
            <Loader2 className="w-4 h-4 animate-spin text-cyber-blue" />
            {t('common.loading')}
          </div>
        ) : mode === 'signin' ? (
          <>
            <p className="mt-1.5 text-[14px] text-ink-secondary text-center">
              {isSignUp ? t('auth.signupTagline') : t('auth.signinTagline')}
            </p>

            {/* Mode switcher */}
            <div className="mt-6 w-full bg-charcoal-surface border border-subtle-border rounded-[14px] p-1 flex gap-1">
              {[
                { label: t('auth.createAccount'), value: true },
                { label: t('auth.signIn'), value: false },
              ].map((tab) => {
                const active = isSignUp === tab.value;
                return (
                  <button
                    key={String(tab.value)}
                    type="button"
                    onClick={() => {
                      setIsSignUp(tab.value);
                      onClearError();
                    }}
                    className={`flex-1 py-2.5 rounded-[10px] text-[13.5px] font-semibold transition-colors ${
                      active
                        ? 'bg-elevated-card text-ink-primary shadow-sm'
                        : 'text-ink-secondary hover:text-ink-primary'
                    }`}
                  >
                    {tab.label}
                  </button>
                );
              })}
            </div>

            <div className="mt-4 w-full bg-charcoal-surface border border-subtle-border rounded-[22px] p-5 flex flex-col gap-3">
              <form onSubmit={handleAuthSubmit} className="flex flex-col gap-3">
                {isSignUp && (
                  <>
                    <label className="flex flex-col gap-1">
                      <span className="text-[12px] font-medium text-ink-secondary px-1">{t('auth.name')}</span>
                      <div className="relative flex items-center">
                        <User className="w-4 h-4 text-ink-tertiary absolute left-3.5" />
                        <input
                          type="text"
                          value={name}
                          onChange={(e) => {
                            setName(e.target.value);
                            onClearError();
                          }}
                          placeholder={t('auth.namePlaceholder')}
                          autoComplete="name"
                          className="w-full bg-deep-obsidian border border-subtle-border focus:border-cyber-blue rounded-[14px] py-3 pl-10 pr-3.5 text-[14px] text-ink-primary placeholder:text-ink-tertiary outline-none transition-colors"
                        />
                      </div>
                    </label>

                    <label className="flex flex-col gap-1">
                      <span className="text-[12px] font-medium text-ink-secondary px-1">{t('auth.username')}</span>
                      <div className="relative flex items-center">
                        <AtSign className="w-4 h-4 text-ink-tertiary absolute left-3.5" />
                        <input
                          type="text"
                          value={username}
                          onChange={(e) => {
                            setUsername(e.target.value);
                            onClearError();
                          }}
                          placeholder="alex.morgan"
                          autoComplete="username"
                          className="w-full bg-deep-obsidian border border-subtle-border focus:border-cyber-blue rounded-[14px] py-3 pl-10 pr-3.5 text-[14px] text-ink-primary placeholder:text-ink-tertiary outline-none transition-colors"
                        />
                      </div>
                    </label>
                  </>
                )}

                <label className="flex flex-col gap-1">
                  <span className="text-[12px] font-medium text-ink-secondary px-1">{t('auth.email')}</span>
                  <div className="relative flex items-center">
                    <Mail className="w-4 h-4 text-ink-tertiary absolute left-3.5" />
                    <input
                      type="email"
                      value={email}
                      onChange={(e) => {
                        setEmail(e.target.value);
                        onClearError();
                      }}
                      placeholder="you@example.com"
                      autoComplete="email"
                      className="w-full bg-deep-obsidian border border-subtle-border focus:border-cyber-blue rounded-[14px] py-3 pl-10 pr-3.5 text-[14px] text-ink-primary placeholder:text-ink-tertiary outline-none transition-colors"
                    />
                  </div>
                </label>

                <label className="flex flex-col gap-1">
                  <span className="text-[12px] font-medium text-ink-secondary px-1">{t('auth.password')}</span>
                  <div className="relative flex items-center">
                    <Lock className="w-4 h-4 text-ink-tertiary absolute left-3.5" />
                    <input
                      type={passwordVisible ? 'text' : 'password'}
                      value={password}
                      onChange={(e) => {
                        setPassword(e.target.value);
                        onClearError();
                      }}
                      placeholder={isSignUp ? t('auth.passwordPlaceholderNew') : t('auth.passwordPlaceholder')}
                      autoComplete={isSignUp ? 'new-password' : 'current-password'}
                      className="w-full bg-deep-obsidian border border-subtle-border focus:border-cyber-blue rounded-[14px] py-3 pl-10 pr-10 text-[14px] text-ink-primary placeholder:text-ink-tertiary outline-none transition-colors"
                    />
                    <button
                      type="button"
                      onClick={() => setPasswordVisible((v) => !v)}
                      aria-label={passwordVisible ? 'Hide password' : 'Show password'}
                      className="absolute right-3 text-ink-secondary hover:text-ink-primary"
                    >
                      {passwordVisible ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                    </button>
                  </div>
                </label>

                {errorMessage && (
                  <div className="bg-snap-crimson/12 text-snap-crimson text-[12.5px] rounded-[10px] px-3 py-2 border border-snap-crimson/25">
                    {errorMessage}
                  </div>
                )}

                <button
                  type="submit"
                  disabled={busy}
                  className="mt-1 w-full bg-cyber-blue hover:bg-cyber-blue-dim disabled:opacity-60 text-matte-black font-bold text-[14px] py-3.5 rounded-[14px] flex items-center justify-center gap-2 transition-colors active:scale-[0.99]"
                >
                  {busy && <Loader2 className="w-4 h-4 animate-spin" />}
                  {isSignUp ? t('auth.createAccount') : t('auth.signIn')}
                </button>
              </form>

              <div className="flex items-center gap-3 my-1">
                <div className="flex-1 h-px bg-subtle-border" />
                <span className="text-[11px] font-semibold uppercase tracking-wider text-ink-tertiary">
                  {t('common.or')}
                </span>
                <div className="flex-1 h-px bg-subtle-border" />
              </div>

              <button
                type="button"
                disabled={busy}
                onClick={onGoogleSignIn}
                className="w-full bg-deep-obsidian hover:bg-elevated-card disabled:opacity-60 border border-soft-border text-ink-primary font-semibold text-[14px] py-3 px-4 rounded-[14px] flex items-center justify-center gap-2.5 transition-colors active:scale-[0.99]"
              >
                <svg viewBox="0 0 24 24" className="w-4.5 h-4.5" aria-hidden="true">
                  <path
                    fill="#4285F4"
                    d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"
                  />
                  <path
                    fill="#34A853"
                    d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"
                  />
                  <path
                    fill="#FBBC05"
                    d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"
                  />
                  <path
                    fill="#EA4335"
                    d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"
                  />
                </svg>
                {t('auth.continueGoogle')}
              </button>
            </div>

            <p className="mt-4 text-[12px] text-ink-tertiary text-center">
              {t('auth.syncedNote')}
            </p>
          </>
        ) : mode === 'verify-email' ? (
          <>
            <p className="mt-1.5 text-[14px] text-ink-secondary text-center">
              {t('auth.verifyTagline')}
            </p>

            <div className="mt-6 w-full bg-charcoal-surface border border-subtle-border rounded-[22px] p-5 flex flex-col items-center text-center gap-3.5">
              <div className="w-12 h-12 rounded-2xl bg-cyber-blue-container border border-cyber-blue/30 flex items-center justify-center text-cyber-blue">
                <MailCheck className="w-6 h-6" />
              </div>

              <div>
                <p className="text-[14.5px] font-semibold text-ink-primary">
                  {t('auth.checkInbox')}
                </p>
                <p className="mt-1 text-[13px] text-ink-secondary">
                  {t('auth.verifyBody')}{' '}
                  <span className="text-ink-primary font-medium">{userEmail}</span>
                </p>
              </div>

              {errorMessage && (
                <div className="w-full bg-snap-crimson/12 text-snap-crimson text-[12.5px] rounded-[10px] px-3 py-2 border border-snap-crimson/25 text-left">
                  {errorMessage}
                </div>
              )}

              <button
                type="button"
                disabled={busy}
                onClick={onCheckVerification}
                className="w-full bg-cyber-blue hover:bg-cyber-blue-dim disabled:opacity-60 text-matte-black font-bold text-[14px] py-3 rounded-[14px] flex items-center justify-center gap-2"
              >
                {busy ? <Loader2 className="w-4 h-4 animate-spin" /> : <RefreshCw className="w-4 h-4" />}
                {t('auth.iveVerified')}
              </button>

              <div className="w-full flex gap-2">
                <button
                  type="button"
                  disabled={busy}
                  onClick={onResendVerification}
                  className="flex-1 bg-deep-obsidian hover:bg-elevated-card border border-subtle-border text-ink-primary font-semibold text-[13px] py-2.5 rounded-[12px]"
                >
                  {t('auth.resendEmail')}
                </button>
                <button
                  type="button"
                  onClick={onSignOut}
                  className="flex-1 bg-deep-obsidian hover:bg-elevated-card border border-subtle-border text-ink-secondary font-semibold text-[13px] py-2.5 rounded-[12px] inline-flex items-center justify-center gap-1.5"
                >
                  <LogOut className="w-3.5 h-3.5" />
                  {t('auth.signOut')}
                </button>
              </div>
            </div>
          </>
        ) : (
          <>
            <p className="mt-1.5 text-[14px] text-ink-secondary text-center">
              {t('auth.onboardingTagline')}
            </p>

            <form
              onSubmit={handleOnboardingSubmit}
              className="mt-6 w-full bg-charcoal-surface border border-subtle-border rounded-[22px] p-5 flex flex-col gap-3.5"
            >
              {userEmail && (
                <div className="bg-deep-obsidian border border-subtle-border rounded-[12px] px-3 py-2 text-[12px] text-ink-secondary flex items-center justify-between gap-2">
                  <span className="truncate">{userEmail}</span>
                  <button
                    type="button"
                    onClick={onSignOut}
                    className="text-ink-tertiary hover:text-ink-primary inline-flex items-center gap-1 shrink-0"
                  >
                    <LogOut className="w-3.5 h-3.5" />
                    {t('auth.switchAccount')}
                  </button>
                </div>
              )}

              <label className="flex flex-col gap-1">
                <span className="text-[12px] font-medium text-ink-secondary px-1">{t('auth.name')}</span>
                <div className="relative flex items-center">
                  <User className="w-4 h-4 text-ink-tertiary absolute left-3.5" />
                  <input
                    type="text"
                    value={name}
                    onChange={(e) => {
                      setName(e.target.value);
                      onClearError();
                    }}
                    placeholder={t('auth.namePlaceholder')}
                    className="w-full bg-deep-obsidian border border-subtle-border focus:border-cyber-blue rounded-[14px] py-3 pl-10 pr-3.5 text-[14px] text-ink-primary placeholder:text-ink-tertiary outline-none transition-colors"
                  />
                </div>
              </label>

              <label className="flex flex-col gap-1">
                <span className="text-[12px] font-medium text-ink-secondary px-1">{t('auth.username')}</span>
                <div className="relative flex items-center">
                  <AtSign className="w-4 h-4 text-ink-tertiary absolute left-3.5" />
                  <input
                    type="text"
                    value={username}
                    onChange={(e) => {
                      setUsername(e.target.value);
                      onClearError();
                    }}
                    placeholder="alex.morgan"
                    className="w-full bg-deep-obsidian border border-subtle-border focus:border-cyber-blue rounded-[14px] py-3 pl-10 pr-3.5 text-[14px] text-ink-primary placeholder:text-ink-tertiary outline-none transition-colors"
                  />
                </div>
              </label>

              {errorMessage && (
                <div className="bg-snap-crimson/12 text-snap-crimson text-[12.5px] rounded-[10px] px-3 py-2 border border-snap-crimson/25">
                  {errorMessage}
                </div>
              )}

              <button
                type="submit"
                disabled={busy}
                className="mt-1 w-full bg-cyber-blue hover:bg-cyber-blue-dim disabled:opacity-60 text-matte-black font-bold text-[14px] py-3.5 rounded-[14px] flex items-center justify-center gap-2 transition-colors"
              >
                {busy && <Loader2 className="w-4 h-4 animate-spin" />}
                {t('auth.createProfile')}
              </button>
            </form>
          </>
        )}
      </div>
    </div>
  );
};
