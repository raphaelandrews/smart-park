import { keepPreviousData } from "@tanstack/react-query";
import { Button } from "@web/ui/components/button";
import { Add01Icon, Clock01Icon, CreditCardIcon } from "@hugeicons/core-free-icons";
import { HugeiconsIcon } from "@hugeicons/react";
import { useMemo, useState } from "react";

import type { PaymentResponseDTO } from "@/api/generated";
import { useListPayments } from "@/api/generated";
import { toLookupMap, useAllPayments, useAllTickets } from "@/api/lookups";
import type { DataTableColumn } from "@/components/data-table";
import { DataTable } from "@/components/data-table";
import { MediaThumb } from "@/components/media-thumb";
import { PageHeader } from "@/components/page-header";
import { Pagination } from "@/components/pagination";
import { PaymentDateDialog } from "@/features/payments/payment-date-dialog";
import { PaymentDialog } from "@/features/payments/payment-dialog";
import type { RowAction } from "@/components/row-actions-menu";
import { RowActionsMenu } from "@/components/row-actions-menu";
import { StatusBadge } from "@/components/status-badge";
import { formatCompactDateTime, formatCurrency, formatDateTime } from "@/lib/format";
import { isTicketOpen } from "@/lib/parking";
import type { SortState } from "@/lib/table";
import { toSortParam } from "@/lib/table";

const PAGE_SIZE = 10;

export function PaymentsPage() {
  const [page, setPage] = useState(0);
  const [sort, setSort] = useState<SortState>({
    field: "paymentDateTime",
    direction: "desc",
  });
  const [dialogOpen, setDialogOpen] = useState(false);
  const [dateOpen, setDateOpen] = useState(false);
  const [datePayment, setDatePayment] = useState<PaymentResponseDTO | null>(null);

  const query = useListPayments(
    { page, size: PAGE_SIZE, sort: toSortParam(sort) },
    { query: { placeholderData: keepPreviousData, meta: { skipGlobalErrorToast: true } } },
  );
  const pageData = query.data?.data;

  const tickets = useAllTickets();
  const allPayments = useAllPayments();

  const ticketMap = useMemo(() => toLookupMap(tickets.items), [tickets.items]);

  const paidTicketIds = useMemo(
    () =>
      new Set(
        allPayments.items.flatMap((payment) =>
          payment.ticketId !== undefined && payment.active !== false ? [payment.ticketId] : [],
        ),
      ),
    [allPayments.items],
  );

  const unpaidTickets = useMemo(
    () =>
      tickets.items
        .filter(
          (ticket) =>
            ticket.id !== undefined && ticket.active !== false && !paidTicketIds.has(ticket.id),
        )
        .sort((first, second) => {
          const openDelta = Number(isTicketOpen(second)) - Number(isTicketOpen(first));
          if (openDelta !== 0) {
            return openDelta;
          }
          return (second.entryTime ?? "").localeCompare(first.entryTime ?? "");
        }),
    [tickets.items, paidTicketIds],
  );

  function openCreate() {
    setDialogOpen(true);
  }

  const actionsFor = (payment: PaymentResponseDTO): RowAction[] => [
    {
      label: "Editar data",
      icon: Clock01Icon,
      onSelect: () => {
        setDatePayment(payment);
        setDateOpen(true);
      },
    },
  ];

  const columns: DataTableColumn<PaymentResponseDTO>[] = [
    {
      id: "id",
      header: "Pagamento",
      sortField: "id",
      cell: (payment) => (
        <div className="flex items-center gap-3">
          <MediaThumb icon={CreditCardIcon} size="sm" />
          <span className="font-medium">#{payment.id ?? "—"}</span>
        </div>
      ),
    },
    {
      id: "ticketId",
      header: "Ticket",
      sortField: "ticket.id",
      cell: (payment) => {
        const ticket = payment.ticketId !== undefined ? ticketMap.get(payment.ticketId) : undefined;
        return (
          <div className="grid gap-0.5">
            <span className="font-medium">#{payment.ticketId ?? "—"}</span>
            <span className="font-mono text-xs text-muted-foreground">
              {ticket?.licensePlate ?? "—"}
              {ticket?.parkingSpaceCode ? ` · ${ticket.parkingSpaceCode}` : ""}
            </span>
          </div>
        );
      },
    },
    {
      id: "amount",
      header: "Valor",
      sortField: "amount",
      headerClassName: "text-right",
      className: "text-right",
      cell: (payment) => (
        <span className="font-medium tabular-nums">{formatCurrency(payment.amount)}</span>
      ),
    },
    {
      id: "paymentDateTime",
      header: "Pago em",
      sortField: "paymentDateTime",
      cell: (payment) => (
        <span className="text-muted-foreground">{formatDateTime(payment.paymentDateTime)}</span>
      ),
    },
    {
      id: "status",
      header: "Situação",
      cell: (payment) =>
        payment.active === false ? (
          <StatusBadge tone="neutral">Desativado</StatusBadge>
        ) : (
          <StatusBadge tone="success">Ativo</StatusBadge>
        ),
    },
    {
      id: "actions",
      header: "",
      headerClassName: "text-right",
      className: "text-right",
      cell: (payment) => (
        <div className="flex justify-end">
          <RowActionsMenu items={actionsFor(payment)} />
        </div>
      ),
    },
  ];

  return (
    <div className="flex flex-col gap-8">
      <PageHeader
        title="Pagamentos"
        description="Registre pagamentos e encerre sessões em andamento."
        actions={
          <Button onClick={openCreate}>
            <HugeiconsIcon icon={Add01Icon} strokeWidth={2} className="size-4" />
            Novo pagamento
          </Button>
        }
      />

      <section>
        <DataTable
          columns={columns}
          rows={pageData?.content ?? []}
          getRowId={(payment) => payment.id ?? `${payment.ticketId}-${payment.paymentDateTime}`}
          isLoading={query.isPending}
          error={query.error}
          onRetry={() => void query.refetch()}
          sort={sort}
          onSortChange={(nextSort) => {
            setSort(nextSort);
            setPage(0);
          }}
          mobileRow={(payment) => {
            const ticket =
              payment.ticketId !== undefined ? ticketMap.get(payment.ticketId) : undefined;
            return (
              <div className="flex gap-4 px-2 py-6">
                <MediaThumb icon={CreditCardIcon} />
                <div className="flex min-w-0 flex-1 flex-col">
                  <div className="flex items-start justify-between gap-3">
                    <h3 className="truncate text-base leading-6 font-medium">
                      Ticket #{payment.ticketId ?? "—"}
                      {ticket?.licensePlate ? ` · ${ticket.licensePlate}` : ""}
                    </h3>
                    <RowActionsMenu items={actionsFor(payment)} />
                  </div>
                  <p className="truncate text-[13px] leading-[18px] text-muted-foreground">
                    {ticket?.parkingSpaceCode ? `Vaga ${ticket.parkingSpaceCode} · ` : ""}
                    {formatCompactDateTime(payment.paymentDateTime)}
                  </p>
                  <div className="mt-3 flex items-end justify-between gap-3">
                    {payment.active === false ? (
                      <StatusBadge tone="neutral">Desativado</StatusBadge>
                    ) : (
                      <StatusBadge tone="success">Ativo</StatusBadge>
                    )}
                    <span className="shrink-0 text-base leading-6 font-medium tabular-nums">
                      {formatCurrency(payment.amount)}
                    </span>
                  </div>
                </div>
              </div>
            );
          }}
          emptyIcon={<HugeiconsIcon icon={CreditCardIcon} strokeWidth={2} className="size-5" />}
          emptyTitle="Nenhum pagamento registrado"
          emptyDescription="Registre o pagamento de uma sessão para encerrá-la."
          footer={
            <Pagination
              page={page}
              pageSize={PAGE_SIZE}
              totalElements={pageData?.totalElements ?? 0}
              totalPages={pageData?.totalPages ?? 0}
              onPageChange={setPage}
              isFetching={query.isFetching}
            />
          }
        />
      </section>

      <PaymentDialog
        open={dialogOpen}
        onOpenChange={setDialogOpen}
        tickets={unpaidTickets}
        loading={tickets.query.isPending || allPayments.query.isPending}
        onPaid={() => setPage(0)}
      />

      <PaymentDateDialog
        open={dateOpen}
        onOpenChange={setDateOpen}
        payment={datePayment}
        onUpdated={() => setPage(0)}
      />
    </div>
  );
}
