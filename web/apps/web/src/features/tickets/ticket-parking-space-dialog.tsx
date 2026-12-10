import { useQueryClient } from "@tanstack/react-query";
import { useForm, useStore } from "@tanstack/react-form";
import { useEffect, useMemo, useState } from "react";
import { toast } from "sonner";

import { getErrorMessage } from "@/api/errors";
import type { TicketResponseDTO } from "@/api/generated";
import {
  getFindTicketsByEntryPeriodQueryKey,
  getListAvailableParkingSpacesQueryKey,
  getListTicketsQueryKey,
  useUpdateTicketParkingSpace,
} from "@/api/generated";
import { useAllParkingSpaces, useAvailableParkingSpaces } from "@/api/lookups";
import { FormDialog } from "@/components/form-dialog";
import { FormError } from "@/components/forms/form-fields";
import { FormSelectField } from "@/components/forms/tanstack-fields";
import { ticketParkingSpaceSchema } from "@/lib/validation";

interface TicketParkingSpaceDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  ticket: TicketResponseDTO | null;
  onUpdated?: () => void;
}

export function TicketParkingSpaceDialog({
  open,
  onOpenChange,
  ticket,
  onUpdated,
}: TicketParkingSpaceDialogProps) {
  const queryClient = useQueryClient();
  const [formError, setFormError] = useState<string | null>(null);

  const allSpaces = useAllParkingSpaces();
  const availableSpaces = useAvailableParkingSpaces();

  const updateParkingSpace = useUpdateTicketParkingSpace({
    mutation: { meta: { skipGlobalErrorToast: true } },
  });

  const options = useMemo(() => {
    const currentSpace = allSpaces.items.find((space) => space.id === ticket?.parkingSpaceId);
    const result = [{ value: "none", label: "Sem vaga" }];

    for (const space of availableSpaces.items) {
      if (space.id === undefined) {
        continue;
      }
      result.push({
        value: String(space.id),
        label: `${space.code ?? "—"} · ${space.parkingSpaceTypeName ?? "Sem tipo"}`,
      });
    }

    if (
      currentSpace?.id !== undefined &&
      !availableSpaces.items.some((space) => space.id === currentSpace.id)
    ) {
      result.push({
        value: String(currentSpace.id),
        label: `${currentSpace.code ?? "—"} · ${currentSpace.parkingSpaceTypeName ?? "Sem tipo"} (atual)`,
      });
    }

    return result;
  }, [allSpaces.items, availableSpaces.items, ticket?.parkingSpaceId]);

  const form = useForm({
    defaultValues: {
      parkingSpaceId: "none",
    },
    validators: {
      onChange: ticketParkingSpaceSchema,
      onSubmit: ticketParkingSpaceSchema,
    },
    listeners: {
      onChange: () => setFormError(null),
    },
    onSubmit: async ({ value }) => {
      setFormError(null);
      const parsed = ticketParkingSpaceSchema.safeParse(value);
      if (!parsed.success || !ticket?.id) {
        return;
      }

      try {
        await updateParkingSpace.mutateAsync({
          id: ticket.id,
          data: {
            parkingSpaceId:
              parsed.data.parkingSpaceId === "none"
                ? undefined
                : Number(parsed.data.parkingSpaceId),
          },
        });
        toast.success(
          parsed.data.parkingSpaceId === "none" ? "Vaga removida." : "Vaga atualizada.",
        );
        onOpenChange(false);
        onUpdated?.();
        await Promise.all([
          queryClient.invalidateQueries({ queryKey: getListTicketsQueryKey() }),
          queryClient.invalidateQueries({
            queryKey: getListAvailableParkingSpacesQueryKey(),
          }),
          queryClient.invalidateQueries({
            queryKey: getFindTicketsByEntryPeriodQueryKey(),
          }),
        ]);
      } catch (error) {
        setFormError(getErrorMessage(error));
      }
    },
  });

  useEffect(() => {
    if (!open || !ticket) {
      return;
    }
    form.reset({
      parkingSpaceId: ticket.parkingSpaceId ? String(ticket.parkingSpaceId) : "none",
    });
    setFormError(null);
  }, [open, ticket, form]);

  const formSubmitting = useStore(form.store, (state) => state.isSubmitting);
  const isSubmitting = formSubmitting || updateParkingSpace.isPending;

  return (
    <FormDialog
      open={open}
      onOpenChange={onOpenChange}
      title="Alterar vaga"
      description="Atribua uma vaga livre ou remova a vaga atual do ticket."
      onSubmit={(event) => {
        event.preventDefault();
        event.stopPropagation();
        void form.handleSubmit();
      }}
      submitLabel="Salvar vaga"
      submitVariant="ink"
      isSubmitting={isSubmitting}
    >
      <FormError message={formError} />
      <form.Field name="parkingSpaceId">
        {(field) => (
          <FormSelectField
            field={field}
            id="ticket-parking-space"
            label="Vaga"
            options={options}
            loading={allSpaces.query.isPending || availableSpaces.query.isPending}
            placeholder="Selecione a vaga"
            description="Somente vagas livres aparecem, além da vaga atual do ticket."
          />
        )}
      </form.Field>
    </FormDialog>
  );
}
