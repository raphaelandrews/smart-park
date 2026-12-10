import { useQueryClient } from "@tanstack/react-query";
import { useForm, useStore } from "@tanstack/react-form";
import { useEffect, useState } from "react";
import { toast } from "sonner";

import { getErrorMessage } from "@/api/errors";
import type { TicketResponseDTO } from "@/api/generated";
import {
  getFindPaymentsByPeriodQueryKey,
  getFindTicketsByEntryPeriodQueryKey,
  getListAvailableParkingSpacesQueryKey,
  getListPaymentsQueryKey,
  getListTicketsQueryKey,
  useUpdateTicket1,
} from "@/api/generated";
import { FormDialog } from "@/components/form-dialog";
import { FormError } from "@/components/forms/form-fields";
import { FormTextField } from "@/components/forms/tanstack-fields";
import { toApiDateTime, toDateTimeLocal } from "@/lib/format";
import { ticketTimeUpdateSchema } from "@/lib/validation";

interface TicketTimesDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  ticket: TicketResponseDTO | null;
  onUpdated?: () => void;
}

export function TicketTimesDialog({
  open,
  onOpenChange,
  ticket,
  onUpdated,
}: TicketTimesDialogProps) {
  const queryClient = useQueryClient();
  const [formError, setFormError] = useState<string | null>(null);

  const updateTicket = useUpdateTicket1({
    mutation: { meta: { skipGlobalErrorToast: true } },
  });

  const form = useForm({
    defaultValues: {
      entryTime: "",
      exitTime: "",
    },
    validators: {
      onChange: ticketTimeUpdateSchema,
      onSubmit: ticketTimeUpdateSchema,
    },
    listeners: {
      onChange: () => setFormError(null),
    },
    onSubmit: async ({ value }) => {
      setFormError(null);
      const parsed = ticketTimeUpdateSchema.safeParse(value);
      if (!parsed.success || !ticket?.id || ticket.vehicleId === undefined) {
        return;
      }

      try {
        await updateTicket.mutateAsync({
          id: ticket.id,
          data: {
            vehicleId: ticket.vehicleId,
            parkingSpaceId: ticket.parkingSpaceId,
            entryTime: toApiDateTime(parsed.data.entryTime) ?? undefined,
            exitTime: toApiDateTime(parsed.data.exitTime) ?? undefined,
            active: ticket.active ?? true,
          },
        });
        toast.success("Horários atualizados.");
        onOpenChange(false);
        onUpdated?.();
        await Promise.all([
          queryClient.invalidateQueries({ queryKey: getListTicketsQueryKey() }),
          queryClient.invalidateQueries({ queryKey: getListPaymentsQueryKey() }),
          queryClient.invalidateQueries({
            queryKey: getListAvailableParkingSpacesQueryKey(),
          }),
          queryClient.invalidateQueries({
            queryKey: getFindTicketsByEntryPeriodQueryKey(),
          }),
          queryClient.invalidateQueries({
            queryKey: getFindPaymentsByPeriodQueryKey(),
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
      entryTime: toDateTimeLocal(ticket.entryTime),
      exitTime: toDateTimeLocal(ticket.exitTime),
    });
    setFormError(null);
  }, [open, ticket, form]);

  const formSubmitting = useStore(form.store, (state) => state.isSubmitting);
  const isSubmitting = formSubmitting || updateTicket.isPending;

  return (
    <FormDialog
      open={open}
      onOpenChange={onOpenChange}
      title="Editar horários"
      description="A saída deve ser posterior à entrada. Pagamentos ativos são revalidados."
      onSubmit={(event) => {
        event.preventDefault();
        event.stopPropagation();
        void form.handleSubmit();
      }}
      submitLabel="Salvar horários"
      submitVariant="ink"
      isSubmitting={isSubmitting}
    >
      <FormError message={formError} />
      <form.Field name="entryTime">
        {(field) => (
          <FormTextField
            field={field}
            id="ticket-entry-time"
            label="Entrada"
            type="datetime-local"
          />
        )}
      </form.Field>
      <form.Field name="exitTime">
        {(field) => (
          <FormTextField
            field={field}
            id="ticket-exit-time"
            label="Saída"
            type="datetime-local"
            description="Deixe em branco para manter o ticket aberto."
          />
        )}
      </form.Field>
    </FormDialog>
  );
}
