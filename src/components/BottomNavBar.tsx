import React from 'react';
import {
  Camera,
  Flame,
  MessageCircle,
  User,
  Users,
} from 'lucide-react';
import { AppTab } from '../types/models';
import { useI18n } from '../i18n/LanguageContext';
import type { TranslationKey } from '../i18n/translations';

const TAB_KEYS: Record<AppTab, TranslationKey> = {
  [AppTab.CHATS]: 'nav.chats',
  [AppTab.STORIES]: 'nav.stories',
  [AppTab.CAMERA]: 'nav.camera',
  [AppTab.FRIENDS]: 'nav.friends',
  [AppTab.PROFILE]: 'nav.profile',
};

interface NavProps {
  activeTab: AppTab;
  onSelectTab: (tab: AppTab) => void;
  unreadChats: number;
  pendingRequests: number;
}

export const DesktopNavRail: React.FC<NavProps> = ({
  activeTab,
  onSelectTab,
  unreadChats,
  pendingRequests,
}) => {
  const { t } = useI18n();
  const items: Array<{ tab: AppTab; icon: React.ReactNode; badge?: number }> = [
    { tab: AppTab.CHATS, icon: <MessageCircle className="w-5 h-5" />, badge: unreadChats },
    { tab: AppTab.STORIES, icon: <Flame className="w-5 h-5" /> },
    { tab: AppTab.CAMERA, icon: <Camera className="w-5 h-5" /> },
    { tab: AppTab.FRIENDS, icon: <Users className="w-5 h-5" />, badge: pendingRequests },
    { tab: AppTab.PROFILE, icon: <User className="w-5 h-5" /> },
  ];

  return (
    <nav className="w-[74px] shrink-0 h-full bg-deep-obsidian border-r border-subtle-border flex flex-col items-center py-4 justify-between select-none">
      <button
        onClick={() => onSelectTab(AppTab.CHATS)}
        title="Textit"
        className="w-11 h-11 rounded-[14px] overflow-hidden border border-subtle-border hover:border-cyber-blue/60 transition-colors bg-charcoal-surface flex items-center justify-center"
      >
        <img
          src="/src/assets/images/img_app_icon_fg.jpg"
          alt="Textit"
          className="w-full h-full object-cover"
        />
      </button>

      <div className="flex flex-col items-center gap-2">
        {items.map(({ tab, icon, badge }) => {
          const active = activeTab === tab;
          const isCam = tab === AppTab.CAMERA;
          return (
            <button
              key={tab}
              onClick={() => onSelectTab(tab)}
              title={t(TAB_KEYS[tab])}
              className={`relative w-12 h-12 rounded-[16px] flex flex-col items-center justify-center transition-all ${
                isCam
                  ? active
                    ? 'bg-cyber-blue text-matte-black shadow-lg shadow-cyber-blue/25'
                    : 'bg-cyber-blue-container text-cyber-blue hover:bg-cyber-blue hover:text-matte-black'
                  : active
                    ? 'bg-elevated-card text-cyber-blue border border-soft-border'
                    : 'text-ink-secondary hover:text-ink-primary hover:bg-charcoal-surface'
              }`}
            >
              {icon}
              {badge !== undefined && badge > 0 && (
                <span className="absolute top-1 right-1 min-w-[17px] h-[17px] px-1 rounded-full bg-snap-crimson text-ink-primary text-[10px] font-bold flex items-center justify-center border border-deep-obsidian">
                  {badge > 99 ? '99+' : badge}
                </span>
              )}
            </button>
          );
        })}
      </div>

      <span className="text-[10px] font-semibold tracking-wider text-ink-tertiary uppercase">
        Textit
      </span>
    </nav>
  );
};

export const MobileBottomNav: React.FC<NavProps> = ({
  activeTab,
  onSelectTab,
  unreadChats,
  pendingRequests,
}) => {
  const { t } = useI18n();
  const items: Array<{ tab: AppTab; icon: React.ReactNode; badge?: number }> = [
    { tab: AppTab.CHATS, icon: <MessageCircle className="w-[21px] h-[21px]" />, badge: unreadChats },
    { tab: AppTab.STORIES, icon: <Flame className="w-[21px] h-[21px]" /> },
    { tab: AppTab.CAMERA, icon: <Camera className="w-[22px] h-[22px]" /> },
    { tab: AppTab.FRIENDS, icon: <Users className="w-[21px] h-[21px]" />, badge: pendingRequests },
    { tab: AppTab.PROFILE, icon: <User className="w-[21px] h-[21px]" /> },
  ];

  return (
    <nav className="shrink-0 w-full bg-deep-obsidian/95 backdrop-blur-md border-t border-subtle-border px-2 pt-2 pb-2.5 flex items-center justify-around select-none">
      {items.map(({ tab, icon, badge }) => {
        const active = activeTab === tab;
        const isCam = tab === AppTab.CAMERA;
        if (isCam) {
          return (
            <button
              key={tab}
              onClick={() => onSelectTab(tab)}
              aria-label={t('nav.camera')}
              className={`-mt-4 w-13 h-13 rounded-full flex items-center justify-center border-[3px] border-matte-black transition-transform active:scale-95 shadow-lg ${
                active
                  ? 'bg-cyber-blue text-matte-black'
                  : 'bg-elevated-card text-cyber-blue border-cyber-blue/40'
              }`}
            >
              {icon}
            </button>
          );
        }
        return (
          <button
            key={tab}
            onClick={() => onSelectTab(tab)}
            className={`relative flex flex-col items-center gap-0.5 px-3 py-1 rounded-xl transition-colors ${
              active ? 'text-cyber-blue' : 'text-ink-secondary hover:text-ink-primary'
            }`}
          >
            {icon}
            <span className="text-[10px] font-semibold">{t(TAB_KEYS[tab])}</span>
            {badge !== undefined && badge > 0 && (
              <span className="absolute top-0 right-1.5 min-w-[16px] h-[16px] px-1 rounded-full bg-snap-crimson text-ink-primary text-[9px] font-bold flex items-center justify-center border border-deep-obsidian">
                {badge > 99 ? '99+' : badge}
              </span>
            )}
          </button>
        );
      })}
    </nav>
  );
};
