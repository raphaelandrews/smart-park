import { useQueryClient } from "@tanstack/react-query";
import { useForm, useStore } from "@tanstack/react-form";
import { useEffect, useState } from "react";
import { toast } from "sonner";

import { getErrorMessage } from "@/api/errors";
import type { PaymentResponseDTO } from "@/api/generated";
import {
  getFindPaymentsByPeriodQueryKey,
  getListPaymentsQueryKey,
  useUpdatePayment,
} from "@/api/generated";
import { FormDialog } from "@/components/form-dialog";
import { FormError } from "@/components/forms/form-fields";
import { FormTextField } from "@/components/forms/tanstack-fields";
import { toApiDateTime, toDateTimeLocal } from "@/lib/format";
import { paymentTimeUpdateSchema } from "@/lib/validation";

interface PaymentDateDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  payment: PaymentResponseDTO | null;
  onUpdated?: () => void;
}

export function PaymentDateDialog({
  open,
  onOpenChange,
  payment,
  onUpdated,
}: PaymentDateDialogProps) {
  const queryClient = useQueryClient();
  const [formError, setFormError] = useState<string | null>(null);

  const updatePayment = useUpdatePayment({
    mutation: { meta: { skipGlobalErrorToast: true } },
  });

  const form = useForm({
    defaultValues: {
      paymentDateTime: "",
    },
    validators: {
      onChange: paymentTimeUpdateSchema,
      onSubmit: paymentTimeUpdateSchema,
    },
    listeners: {
      onChange: () => setFormError(null),
    },
    onSubmit: async ({ value }) => {
      setFormError(null);
      const parsed = paymentTimeUpdateSchema.safeParse(value);
      if (!parsed.success || !payment?.id || payment.ticketId === undefined) {
        return;
      }

      try {
        await updatePayment.mutateAsync({
          id: payment.id,
          data: {
            ticketId: payment.ticketId,
            paymentDateTime: toApiDateTime(parsed.data.paymentDateTime) ?? undefined,
          },
        });
        toast.success("Data do pagamento atualizada.");
        onOpenChange(false);
        onUpdated?.();
        await Promise.all([
          queryClient.invalidateQueries({ queryKey: getListPaymentsQueryKey() }),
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
    if (!open || !payment) {
      return;
    }
    form.reset({
      paymentDateTime: toDateTimeLocal(payment.paymentDateTime),
    });
    setFormError(null);
  }, [open, payment, form]);

  const formSubmitting = useStore(form.store, (state) => state.isSubmitting);
  const isSubmitting = formSubmitting || updatePayment.isPending;

  return (
    <FormDialog
      open={open}
      onOpenChange={onOpenChange}
      title="Editar data do pagamento"
      description="O pagamento deve ficar entre a entrada e a saída do ticket."
      onSubmit={(event) => {
        event.preventDefault();
        event.stopPropagation();
        void form.handleSubmit();
      }}
      submitLabel="Salvar data"
      submitVariant="ink"
      isSubmitting={isSubmitting}
    >
      <FormError message={formError} />
      <form.Field name="paymentDateTime">
        {(field) => (
          <FormTextField
            field={field}
            id="payment-date-time"
            label="Pago em"
            type="datetime-local"
          />
        )}
      </form.Field>
    </FormDialog>
  );
}
