import React from 'react';

interface State {
  hasError: boolean;
  message: string;
}

export class ErrorBoundary extends React.Component<
  { children: React.ReactNode },
  State
> {
  state: State = { hasError: false, message: '' };

  static getDerivedStateFromError(error: Error): State {
    return {
      hasError: true,
      message: error.message || 'Something went wrong.',
    };
  }

  componentDidCatch(error: Error): void {
    console.error('Application Error:', error);
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="h-full w-full bg-matte-black text-ink-primary flex items-center justify-center p-6">
          <div className="max-w-md w-full bg-charcoal-surface border border-subtle-border rounded-[22px] p-6 text-center">
            <h1 className="text-[20px] font-bold text-ink-primary">
              Something went wrong
            </h1>
            <p className="mt-2 text-[13px] text-ink-secondary break-words">
              {this.state.message}
            </p>
            <button
              onClick={() => window.location.reload()}
              className="mt-5 bg-cyber-blue hover:bg-cyber-blue-dim text-matte-black font-bold text-[13.5px] px-5 py-2.5 rounded-full"
            >
              Reload Textit
            </button>
          </div>
        </div>
      );
    }
    return this.props.children;
  }
}
