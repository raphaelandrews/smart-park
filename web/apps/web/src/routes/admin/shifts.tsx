import { createFileRoute } from "@tanstack/react-router";

import { ShiftsPage } from "@/features/shifts/shifts-page";

export const Route = createFileRoute("/admin/shifts")({
  component: ShiftsPage,
});
