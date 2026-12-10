import { createContext, forwardRef, useContext, type ReactNode } from 'react';

const Locked = createContext(false);

// While the save of a form waits, its fields take no change, so that nothing is typed into a form that the save replaces.
export const FormBody = forwardRef<HTMLDivElement, { saving: boolean; children: ReactNode }>(function FormBody({ saving, children }, ref) {
    return (
        <Locked.Provider value={saving}>
            <div ref={ref}>{children}</div>
        </Locked.Provider>
    );
});

export const useLocked = (): boolean => useContext(Locked);
