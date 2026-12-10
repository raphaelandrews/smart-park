import { keepPreviousData } from "@tanstack/react-query";
import { Button } from "@web/ui/components/button";
import { Card, CardAction, CardDescription, CardHeader, CardTitle } from "@web/ui/components/card";
import {
  Bus01Icon,
  Car01Icon,
  Clock01Icon,
  CreditCardIcon,
  Motorbike01Icon,
  Ticket01Icon,
  TruckIcon,
} from "@hugeicons/core-free-icons";
import { HugeiconsIcon } from "@hugeicons/react";
import { useMemo, useState } from "react";

import type { PaymentResponseDTO, TicketResponseDTO } from "@/api/generated";
import {
  useFindPaymentsByPeriod,
  useFindTicketsByEntryPeriod,
  useFindVehicleTotalsByType,
} from "@/api/generated";
import type { DataTableColumn } from "@/components/data-table";
import { DataTable } from "@/components/data-table";
import { TextField } from "@/components/forms/form-fields";
import { MediaThumb } from "@/components/media-thumb";
import { PageHeader } from "@/components/page-header";
import { Pagination } from "@/components/pagination";
import { StatusBadge } from "@/components/status-badge";
import {
  formatCurrency,
  formatDateTime,
  formatDateTimeLocalInput,
  formatDurationMinutes,
  formatNumber,
  getDurationMinutes,
  getElapsedMinutes,
  toApiDateTime,
} from "@/lib/format";
import { getVehicleTypeLabel } from "@/lib/labels";
import { isTicketOpen } from "@/lib/parking";

const PAGE_SIZE = 10;

const TYPE_ORDER = ["CAR", "MOTORCYCLE", "TRUCK", "BUS"] as const;

const TYPE_ICON = {
  CAR: Car01Icon,
  MOTORCYCLE: Motorbike01Icon,
  TRUCK: TruckIcon,
  BUS: Bus01Icon,
} as const;

function todayRange() {
  const now = new Date();
  const start = new Date(now.getFullYear(), now.getMonth(), now.getDate(), 0, 0);
  const end = new Date(now.getFullYear(), now.getMonth(), now.getDate(), 23, 59);
  return {
    start: formatDateTimeLocalInput(start),
    end: formatDateTimeLocalInput(end),
  };
}

type ShiftTab = "tickets" | "payments";

export function ShiftsPage() {
  const [range, setRange] = useState(todayRange);
  const [tab, setTab] = useState<ShiftTab>("tickets");
  const [ticketPage, setTicketPage] = useState(0);
  const [paymentPage, setPaymentPage] = useState(0);

  const apiStart = toApiDateTime(range.start);
  const apiEnd = toApiDateTime(range.end);
  const validRange = Boolean(apiStart && apiEnd && apiStart < apiEnd);

  const totals = useFindVehicleTotalsByType();
  const tickets = useFindTicketsByEntryPeriod(
    {
      start: apiStart ?? "",
      end: apiEnd ?? "",
      page: ticketPage,
      size: PAGE_SIZE,
    },
    {
      query: {
        enabled: validRange && tab === "tickets",
        placeholderData: keepPreviousData,
        meta: { skipGlobalErrorToast: true },
      },
    },
  );
  const payments = useFindPaymentsByPeriod(
    {
      start: apiStart ?? "",
      end: apiEnd ?? "",
      page: paymentPage,
      size: PAGE_SIZE,
    },
    {
      query: {
        enabled: validRange && tab === "payments",
        placeholderData: keepPreviousData,
        meta: { skipGlobalErrorToast: true },
      },
    },
  );

  const ticketPageData = tickets.data?.data;
  const paymentPageData = payments.data?.data;

  const totalsByType = useMemo(() => {
    const map = new Map<string, number>();
    for (const item of totals.data?.data ?? []) {
      if (item.vehicleType) {
        map.set(item.vehicleType, item.total ?? 0);
      }
    }
    return map;
  }, [totals.data?.data]);

  const ticketColumns: DataTableColumn<TicketResponseDTO>[] = [
    {
      id: "id",
      header: "Ticket",
      cell: (ticket) => (
        <div className="flex items-center gap-3">
          <MediaThumb icon={Ticket01Icon} size="sm" />
          <div className="grid gap-0.5">
            <span className="font-medium">#{ticket.id ?? "—"}</span>
            <span className="font-mono text-xs text-muted-foreground">
              {ticket.licensePlate ?? "—"}
            </span>
          </div>
        </div>
      ),
    },
    {
      id: "parkingSpaceCode",
      header: "Vaga",
      cell: (ticket) => ticket.parkingSpaceCode ?? "—",
    },
    {
      id: "entryTime",
      header: "Entrada",
      cell: (ticket) => (
        <span className="text-muted-foreground">{formatDateTime(ticket.entryTime)}</span>
      ),
    },
    {
      id: "exitTime",
      header: "Saída",
      cell: (ticket) => (
        <span className="text-muted-foreground">
          {ticket.exitTime ? formatDateTime(ticket.exitTime) : "Em aberto"}
        </span>
      ),
    },
    {
      id: "duration",
      header: "Duração",
      headerClassName: "text-right",
      className: "text-right",
      cell: (ticket) => {
        const minutes = isTicketOpen(ticket)
          ? getElapsedMinutes(ticket.entryTime)
          : getDurationMinutes(ticket.entryTime, ticket.exitTime);
        return <span className="tabular-nums">{formatDurationMinutes(minutes)}</span>;
      },
    },
    {
      id: "status",
      header: "Situação",
      cell: (ticket) => (
        <StatusBadge tone={isTicketOpen(ticket) ? "warning" : "neutral"}>
          {isTicketOpen(ticket) ? "Aberto" : "Encerrado"}
        </StatusBadge>
      ),
    },
  ];

  const paymentColumns: DataTableColumn<PaymentResponseDTO>[] = [
    {
      id: "id",
      header: "Pagamento",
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
      cell: (payment) => <span className="font-medium">#{payment.ticketId ?? "—"}</span>,
    },
    {
      id: "amount",
      header: "Valor",
      headerClassName: "text-right",
      className: "text-right",
      cell: (payment) => (
        <span className="font-medium tabular-nums">{formatCurrency(payment.amount)}</span>
      ),
    },
    {
      id: "paymentDateTime",
      header: "Pago em",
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
  ];

  return (
    <div className="flex flex-col gap-8">
      <PageHeader
        title="Turnos"
        description="Confira entradas e recebimentos por período e a composição da frota."
      />

      <section>
        <div className="grid grid-cols-2 gap-2 xl:grid-cols-4">
          {TYPE_ORDER.map((type) => {
            const Icon = TYPE_ICON[type];
            return (
              <Card key={type} size="sm">
                <CardHeader>
                  <CardDescription className="text-xs font-medium">
                    {getVehicleTypeLabel(type)}
                  </CardDescription>
                  <CardTitle className="text-2xl font-medium tabular-nums">
                    {totals.isPending ? "…" : formatNumber(totalsByType.get(type) ?? 0)}
                  </CardTitle>
                  <CardDescription className="text-[13px] leading-[18px]">
                    veículos ativos
                  </CardDescription>
                  <CardAction>
                    <span className="flex size-10 items-center justify-center rounded-lg bg-muted text-muted-foreground">
                      <HugeiconsIcon icon={Icon} strokeWidth={2} className="size-5" />
                    </span>
                  </CardAction>
                </CardHeader>
              </Card>
            );
          })}
        </div>
      </section>

      <section className="rounded-xl border border-border bg-card p-4">
        <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-[1fr_1fr_auto] lg:items-end">
          <TextField
            id="shift-start"
            label="Início"
            type="datetime-local"
            value={range.start}
            onChange={(value) => {
              setRange((current) => ({ ...current, start: value }));
              setTicketPage(0);
              setPaymentPage(0);
            }}
          />
          <TextField
            id="shift-end"
            label="Fim"
            type="datetime-local"
            value={range.end}
            onChange={(value) => {
              setRange((current) => ({ ...current, end: value }));
              setTicketPage(0);
              setPaymentPage(0);
            }}
          />
          <Button
            type="button"
            variant="outline"
            className="h-10"
            onClick={() => {
              setRange(todayRange());
              setTicketPage(0);
              setPaymentPage(0);
            }}
          >
            Hoje
          </Button>
        </div>
        {validRange ? null : (
          <p className="mt-3 text-sm text-danger">
            Informe um intervalo válido: o início deve ser anterior ao fim.
          </p>
        )}
      </section>

      <div className="flex flex-wrap items-center gap-1.5" role="tablist" aria-label="Turnos">
        <Button
          type="button"
          role="tab"
          aria-selected={tab === "tickets"}
          variant={tab === "tickets" ? "ink" : "outline"}
          size="sm"
          className="h-11 rounded-full sm:h-8"
          onClick={() => setTab("tickets")}
        >
          <HugeiconsIcon icon={Ticket01Icon} strokeWidth={2} className="size-4" />
          Entradas
        </Button>
        <Button
          type="button"
          role="tab"
          aria-selected={tab === "payments"}
          variant={tab === "payments" ? "ink" : "outline"}
          size="sm"
          className="h-11 rounded-full sm:h-8"
          onClick={() => setTab("payments")}
        >
          <HugeiconsIcon icon={CreditCardIcon} strokeWidth={2} className="size-4" />
          Pagamentos
        </Button>
      </div>

      {tab === "tickets" ? (
        <section>
          <DataTable
            columns={ticketColumns}
            rows={ticketPageData?.content ?? []}
            getRowId={(ticket) => ticket.id ?? ticket.qrCodeToken ?? "unknown"}
            isLoading={tickets.isLoading}
            error={tickets.error}
            onRetry={() => void tickets.refetch()}
            emptyIcon={<HugeiconsIcon icon={Ticket01Icon} strokeWidth={2} className="size-5" />}
            emptyTitle="Nenhuma entrada no período"
            emptyDescription="Ajuste o intervalo para consultar outro turno."
            mobileRow={(ticket) => {
              const minutes = isTicketOpen(ticket)
                ? getElapsedMinutes(ticket.entryTime)
                : getDurationMinutes(ticket.entryTime, ticket.exitTime);
              return (
                <div className="flex gap-4 px-2 py-6">
                  <MediaThumb icon={Ticket01Icon} />
                  <div className="flex min-w-0 flex-1 flex-col">
                    <div className="flex items-start justify-between gap-3">
                      <h3 className="truncate text-base leading-6 font-medium">
                        #{ticket.id ?? "—"} · {ticket.licensePlate ?? "—"}
                      </h3>
                    </div>
                    <p className="truncate text-[13px] leading-[18px] text-muted-foreground">
                      Vaga {ticket.parkingSpaceCode ?? "—"} · {formatDateTime(ticket.entryTime)}
                    </p>
                    <div className="mt-3 flex items-end justify-between gap-3">
                      <StatusBadge tone={isTicketOpen(ticket) ? "warning" : "neutral"}>
                        {isTicketOpen(ticket) ? "Aberto" : "Encerrado"}
                      </StatusBadge>
                      <span className="shrink-0 text-base leading-6 font-medium tabular-nums">
                        {formatDurationMinutes(minutes)}
                      </span>
                    </div>
                  </div>
                </div>
              );
            }}
            footer={
              <Pagination
                page={ticketPage}
                pageSize={PAGE_SIZE}
                totalElements={ticketPageData?.totalElements ?? 0}
                totalPages={ticketPageData?.totalPages ?? 0}
                onPageChange={setTicketPage}
                isFetching={tickets.isFetching}
              />
            }
          />
        </section>
      ) : (
        <section>
          <DataTable
            columns={paymentColumns}
            rows={paymentPageData?.content ?? []}
            getRowId={(payment) => payment.id ?? `${payment.ticketId}-${payment.paymentDateTime}`}
            isLoading={payments.isLoading}
            error={payments.error}
            onRetry={() => void payments.refetch()}
            emptyIcon={<HugeiconsIcon icon={CreditCardIcon} strokeWidth={2} className="size-5" />}
            emptyTitle="Nenhum pagamento no período"
            emptyDescription="Ajuste o intervalo para consultar outro turno."
            mobileRow={(payment) => (
              <div className="flex gap-4 px-2 py-6">
                <MediaThumb icon={CreditCardIcon} />
                <div className="flex min-w-0 flex-1 flex-col">
                  <h3 className="truncate text-base leading-6 font-medium">
                    Pagamento #{payment.id ?? "—"} · Ticket #{payment.ticketId ?? "—"}
                  </h3>
                  <p className="truncate text-[13px] leading-[18px] text-muted-foreground">
                    {formatDateTime(payment.paymentDateTime)}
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
            )}
            footer={
              <Pagination
                page={paymentPage}
                pageSize={PAGE_SIZE}
                totalElements={paymentPageData?.totalElements ?? 0}
                totalPages={paymentPageData?.totalPages ?? 0}
                onPageChange={setPaymentPage}
                isFetching={payments.isFetching}
              />
            }
          />
        </section>
      )}

      <p className="flex items-center gap-2 text-sm text-muted-foreground">
        <HugeiconsIcon icon={Clock01Icon} strokeWidth={2} className="size-4" />
        Consultas por período usam o horário de entrada e o horário do pagamento.
      </p>
    </div>
  );
}
