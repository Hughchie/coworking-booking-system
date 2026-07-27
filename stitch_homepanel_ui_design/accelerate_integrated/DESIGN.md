---
name: Accelerate Integrated
colors:
  surface: '#f9f9f9'
  surface-dim: '#dadada'
  surface-bright: '#f9f9f9'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f3f3f3'
  surface-container: '#eeeeee'
  surface-container-high: '#e8e8e8'
  surface-container-highest: '#e2e2e2'
  on-surface: '#1a1c1c'
  on-surface-variant: '#44474f'
  inverse-surface: '#2f3131'
  inverse-on-surface: '#f1f1f1'
  outline: '#747780'
  outline-variant: '#c4c6d0'
  surface-tint: '#425e91'
  primary: '#002452'
  on-primary: '#ffffff'
  primary-container: '#1b3a6b'
  on-primary-container: '#89a5dd'
  inverse-primary: '#acc7ff'
  secondary: '#964900'
  on-secondary: '#ffffff'
  secondary-container: '#ff8927'
  on-secondary-container: '#642f00'
  tertiary: '#3c1e00'
  on-tertiary: '#ffffff'
  tertiary-container: '#5b3000'
  on-tertiary-container: '#d7985f'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#d7e2ff'
  primary-fixed-dim: '#acc7ff'
  on-primary-fixed: '#001a40'
  on-primary-fixed-variant: '#294678'
  secondary-fixed: '#ffdcc6'
  secondary-fixed-dim: '#ffb786'
  on-secondary-fixed: '#311400'
  on-secondary-fixed-variant: '#723600'
  tertiary-fixed: '#ffdcc1'
  tertiary-fixed-dim: '#fcb87d'
  on-tertiary-fixed: '#2e1500'
  on-tertiary-fixed-variant: '#693c0a'
  background: '#f9f9f9'
  on-background: '#1a1c1c'
  surface-variant: '#e2e2e2'
  status-error: '#D32F2F'
  surface-white: '#FFFFFF'
  border-subtle: '#E0E0E0'
  text-main: '#333333'
typography:
  display-header:
    fontFamily: Hanken Grotesk
    fontSize: 18pt
    fontWeight: '700'
    lineHeight: 24pt
  label-standard:
    fontFamily: Hanken Grotesk
    fontSize: 13pt
    fontWeight: '400'
    lineHeight: 18pt
  table-data:
    fontFamily: Hanken Grotesk
    fontSize: 12pt
    fontWeight: '400'
    lineHeight: 16pt
  status-label:
    fontFamily: Hanken Grotesk
    fontSize: 12pt
    fontWeight: '600'
    lineHeight: 16pt
rounded:
  sm: 0.125rem
  DEFAULT: 0.25rem
  md: 0.375rem
  lg: 0.5rem
  xl: 0.75rem
  full: 9999px
spacing:
  margin-standard: 20px
  gap-edge: 16px
  gap-component: 8px
  sidebar-width: 200px
  button-min-width: 120px
  button-min-height: 35px
---

## Brand & Style

This design system is built for a professional, high-performance co-working management environment. The brand personality is **utilitarian, authoritative, and energetic**, balancing the stability of corporate enterprise with the agility of modern workspace solutions.

The aesthetic follows a **Modern Corporate** style inspired by FlatLaf. It prioritizes information density and clarity over decorative flair. The interface utilizes a flat design philosophy with crisp edges, clear functional zones, and a rigorous structural hierarchy. High-contrast brand colors are used strategically to guide the user's eye toward primary actions and organizational headers, while the rest of the UI remains neutral and focused on data integrity.

## Colors

The color palette is anchored by **Deep Navy Blue**, representing professionalism and the structural foundation of the application. It is used for permanent UI fixtures like the sidebar, headers, and primary panel titles.

**Amber/Orange** serves as the high-visibility accent color. It is reserved exclusively for "Action Highlights"—active states, primary call-to-action buttons, and critical interactive indicators. 

The background follows a standard light-mode configuration using neutral grays and whites to ensure that the content area feels spacious and legible. Error states are handled with a standard semantic red to ensure immediate user recognition of validation issues.

## Typography

The typography system uses **Hanken Grotesk** (as a modern, highly legible equivalent to Segoe UI) to maintain a clean, sans-serif look that excels in data-heavy environments. 

- **Display/Heading**: Reserved for panel titles and primary section headers. Must be bold and distinct.
- **Labels**: Used for form field descriptors and standard UI text. The 13pt size ensures accessibility for enterprise users.
- **Data/Body**: Optimized for density within JTables and text areas, ensuring high information throughput without sacrificing legibility.
- **Status**: Specifically for error messages and inline feedback, often rendered in semantic red.

## Layout & Spacing

The design system employs a **Structured Fluid Grid** model. While the sidebar and headers remain fixed to provide a consistent navigation anchor, the central content area (`pnlContent`) is designed to stretch and fill the available screen real estate.

Key layout rules:
- **Margins**: A standard 20px margin must be maintained between the outer container and the inner content.
- **Hierarchy**: All panels follow a strict vertical stack: fixed-height Header, flexible-height Content area (usually containing a table), and fixed-height Footer for actions.
- **Component Rhythm**: Elements within a form use an 8px vertical gap to maintain tight grouping, while major sections are separated by 16px.

## Elevation & Depth

This system utilizes a **Flat Layering** approach. Hierarchy is established through color blocking and logical containment rather than shadows or blurs.

- **Surface Tiers**: The main background uses the default FlatLaf light gray, while interactive containers and form fields use white to pop against the surface.
- **Dividers**: Thin, low-contrast outlines (`#E0E0E0`) are used to separate form sections. 
- **Header Separation**: A subtle Amber separator line may be used below the navy header to transition into the content area, reinforcing the brand identity.
- **Interactive States**: Depth is conveyed through subtle tonal shifts on hover or click, managed by the FlatLaf engine to ensure a native, responsive feel.

## Shapes

The shape language is **Soft** and professional. Rounded corners are applied conservatively to buttons and input fields (0.25rem) to soften the "industrial" feel of the system without losing its corporate edge. Large containers like panels and tables remain sharp-edged to maximize usable space and reinforce the grid structure.

## Components

- **Buttons**: Primary actions (e.g., "Save", "Book") use the Amber background with white text. Secondary actions use the Navy background. All buttons must meet the minimum 120x35px hit area.
- **Tables (JTable)**: Must be contained within a `JScrollPane`. Headers should be styled with Navy backgrounds or Bold Navy text. Row selection should use a light Amber tint to highlight active data.
- **Input Fields**: Use the standard white background with a subtle border. On focus, the border should transition to a Navy blue glow.
- **Sidebar**: A solid Navy block that acts as the primary navigation. Active menu items are indicated by an Amber "indicator" tab on the leading edge.
- **Status Labels**: Always positioned near the action buttons, using the Status-Error color for validation failures.
- **Cards/Panels**: Use a "Three-Panel Template" for all modules to ensure the title, content, and footer are predictably located.