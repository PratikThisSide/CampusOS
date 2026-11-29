# CampusOS design system baseline

## Source of truth

The current UI uses Tailwind CSS 4 plus shared CSS custom properties in `src/styles.css`. Continue that system rather than introducing a parallel component library during the foundation phase.

## Existing tokens

The `@theme` block in `src/styles.css` defines semantic colors for background, surfaces, text, muted text, borders, accent, status colors, and sidebar. Dark theme overrides use the `.dark` class. Use these semantic variables for new UI instead of hard-coded one-off colors.

## Component conventions

- React + TypeScript components live under `src/components` or `src/pages` following the existing module boundaries.
- Lucide React provides iconography; Framer Motion is already installed for motion.
- Preserve keyboard focus visibility, semantic labels, reduced-motion behavior, and responsive layouts when extending shared controls.
- Avoid introducing a component dependency until a reusable requirement cannot be met with the current stack.

## Foundation gaps to close

The repository currently has global tokens but no dedicated shared UI package, documented spacing/typography scale, component inventory, or accessibility test gate. Build those incrementally from existing screens; do not perform a broad visual rewrite as part of Phase 0.
