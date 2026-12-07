import type { ReactNode } from 'react';

export const Note = ({ children, id }: { children: ReactNode; id?: string }) => (
    <p className="note" id={id}>
        {children}
    </p>
);
